package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunkCreateDraft
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.EntTransactionClient
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.postgres.vector.PgVector
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.TransactionScope
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.nio.file.Files

@Service
class AssetIngestionService(
  private val entClient: EntClient,
  private val objectStorageService: ObjectStorageService,
  private val pdfTextExtractor: PdfTextExtractor,
  private val pdfChunker: PdfChunker,
  private val embeddingService: EmbeddingService,
) {
  private data class EmbeddedChunk(
    val chunk: TextChunk,
    val embedding: FloatArray,
  )

  private val log = LoggerFactory.getLogger(AssetIngestionService::class.java)

  private val ingestionContext: ViewerContext<AppViewer> =
    ViewerContext.privacyBypass_DANGEROUS("asset ingestion")

  fun ingest(assetId: Long) {
    val asset = claimUploadedAsset(assetId)
      ?: return

    entClient
      .withTransaction { tx ->
        lockIngestingAsset(tx, asset)
          ?: return@withTransaction

        val embeddedChunks = try {
          embedChunks(extractChunks(asset))
        } catch (e: Exception) {
          log.error("Asset {} could not be ingested", asset.id, e)

          markIngestionFailed(tx, asset)
          return@withTransaction
        }

        saveChunksAndMarkIngested(tx, asset, embeddedChunks)

        log.info("Asset {} was ingested as {} chunks", asset.id, embeddedChunks.size)
      }
      .getOrThrow()
  }

  private fun claimUploadedAsset(assetId: Long): Asset? {
    return entClient
      .withTransaction { tx ->
        val uploadedAsset = tx.assets
          .query {
            where(Asset.id eq assetId)
            where(Asset.status eq AssetStatus.UPLOADED)
          }
          .forUpdate()
          .skipLocked()
          .firstOrNull(ingestionContext)
          .orRollback()
          ?: return@withTransaction null

        tx.assets
          .update(uploadedAsset.id) {
            status = AssetStatus.INGESTING
          }
          .saveAndLoad(ingestionContext)
          .orRollback()
      }
      .getOrThrow()
  }

  // The lock is held until the transaction ends, which is how AssetIngestionRecovery tells an asset
  // that is being ingested from one whose worker has died.
  private fun TransactionScope.lockIngestingAsset(tx: EntTransactionClient, asset: Asset): Asset? {
    return tx.assets
      .query {
        where(Asset.id eq asset.id)
        where(Asset.status eq AssetStatus.INGESTING)
      }
      .forUpdate()
      .skipLocked()
      .firstOrNull(ingestionContext)
      .orRollback()
  }

  private fun extractChunks(asset: Asset): List<TextChunk> {
    val pdfFile = Files.createTempFile("asset-${asset.id}-", ".pdf")

    try {
      objectStorageService.downloadObject(asset.storageBucket, asset.storageKey, pdfFile)

      return pdfChunker.splitIntoChunks(pdfTextExtractor.extractPages(pdfFile))
    } finally {
      Files.deleteIfExists(pdfFile)
    }
  }

  private fun embedChunks(chunks: List<TextChunk>): List<EmbeddedChunk> {
    val embeddings = embeddingService.fetchEmbeddings(chunks.map { it.content })

    return chunks.zip(embeddings) { chunk, embedding -> EmbeddedChunk(chunk, embedding) }
  }

  private fun TransactionScope.saveChunksAndMarkIngested(
    tx: EntTransactionClient,
    asset: Asset,
    embeddedChunks: List<EmbeddedChunk>,
  ) {
    if (embeddedChunks.isNotEmpty()) {
      val chunkDrafts = embeddedChunks.map { buildChunkDraft(asset, it) }

      tx.assetChunks
        .createMany(ingestionContext, *chunkDrafts.toTypedArray())
        .orRollback()
    }

    tx.assets
      .update(asset.id) {
        status = AssetStatus.INGESTED
      }
      .save(ingestionContext)
      .orRollback()
  }

  private fun buildChunkDraft(asset: Asset, embeddedChunk: EmbeddedChunk): AssetChunkCreateDraft.() -> Unit {
    return {
      assetId = asset.id
      position = embeddedChunk.chunk.position
      pageNumber = embeddedChunk.chunk.pageNumber
      content = embeddedChunk.chunk.content
      embedding = PgVector.of(embeddedChunk.embedding)
    }
  }

  private fun TransactionScope.markIngestionFailed(tx: EntTransactionClient, asset: Asset) {
    tx.assets
      .update(asset.id) {
        status = AssetStatus.INGESTION_FAILED
      }
      .save(ingestionContext)
      .orRollback()
  }
}
