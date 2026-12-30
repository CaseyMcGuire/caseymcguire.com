package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.AssetChunkCreateDraft
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.postgres.vector.PgVector
import entkt.runtime.privacy.ViewerContext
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
  private val log = LoggerFactory.getLogger(AssetIngestionService::class.java)

  private val ingestionContext: ViewerContext<AppViewer> =
    ViewerContext.privacyBypass_DANGEROUS("asset ingestion")

  fun ingest(assetId: Long) {
    val asset = claimUploadedAsset(assetId)
      ?: return

    try {
      val chunks = extractChunks(asset)
      val embeddings = embeddingService.fetchEmbeddings(chunks.map { it.content })

      saveChunksAndMarkIngested(asset, chunks, embeddings)

      log.info("Asset {} was ingested as {} chunks", asset.id, chunks.size)
    } catch (e: Exception) {
      log.error("Asset {} could not be ingested", asset.id, e)

      markIngestionFailed(asset)
    }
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

  private fun extractChunks(asset: Asset): List<TextChunk> {
    val pdfFile = Files.createTempFile("asset-${asset.id}-", ".pdf")

    try {
      objectStorageService.downloadObject(asset.storageBucket, asset.storageKey, pdfFile)

      return pdfChunker.splitIntoChunks(pdfTextExtractor.extractPages(pdfFile))
    } finally {
      Files.deleteIfExists(pdfFile)
    }
  }

  private fun saveChunksAndMarkIngested(asset: Asset, chunks: List<TextChunk>, embeddings: List<FloatArray>) {
    entClient
      .withTransaction { tx ->
        tx.assetChunks
          .deleteMany(ingestionContext, AssetChunk.assetId eq asset.id)
          .orRollback()

        if (chunks.isNotEmpty()) {
          val chunkDrafts = chunks.zip(embeddings).map { (chunk, embedding) ->
            buildChunkDraft(asset, chunk, embedding)
          }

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
      .getOrThrow()
  }

  private fun buildChunkDraft(
    asset: Asset,
    chunk: TextChunk,
    embedding: FloatArray,
  ): AssetChunkCreateDraft.() -> Unit {
    return {
      assetId = asset.id
      position = chunk.position
      pageNumber = chunk.pageNumber
      content = chunk.content
      this.embedding = PgVector.of(embedding)
    }
  }

  private fun markIngestionFailed(asset: Asset) {
    entClient.assets
      .update(asset.id) {
        status = AssetStatus.INGESTION_FAILED
      }
      .save(ingestionContext)
      .getOrThrow()
  }
}
