package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.DocumentMetadata
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.postgres.vector.PgVector
import com.caseymcguiredotcom.ent.schema.AssetChunk as SchemaAssetChunk
import entkt.runtime.privacy.ViewerContext
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class TestAssets(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test asset setup")

  fun createPendingAsset(owner: User, createdAt: Instant = Instant.now()): Asset {
    val asset = createPendingAssetWithoutDocument(owner, createdAt)

    entClient.documentMetadata
      .create(
        displayName = "report.pdf",
        assetId = asset.id,
      )
      .save(setupContext)
      .getOrThrow()

    return asset
  }

  fun createPendingAssetWithoutDocument(owner: User, createdAt: Instant = Instant.now()): Asset {
    return entClient.assets
      .create(
        fileName = "report.pdf",
        storageBucket = "test-bucket",
        storageKey = "assets/${owner.id}/${UUID.randomUUID()}/report.pdf",
        status = AssetStatus.PENDING,
        userId = owner.id,
      ) {
        this.createdAt = createdAt
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun fetchDisplayNameOf(asset: Asset): String {
    return findMetadataOf(asset)!!.displayName
  }

  fun findMetadataOf(asset: Asset): DocumentMetadata? {
    return entClient.documentMetadata.indexes
      .assetId(asset.id)
      .find(setupContext)
      .getOrThrow()
  }

  fun saveTableOfContents(asset: Asset, tableOfContents: List<TableOfContentsEntry>) {
    val metadata = findMetadataOf(asset)
      ?: error("Asset ${asset.id} has no document metadata")

    entClient.documentMetadata
      .update(metadata.id) {
        this.tableOfContents = tableOfContents
      }
      .save(setupContext)
      .getOrThrow()
  }

  fun createAssetWithStatus(owner: User, status: AssetStatus): Asset {
    var asset = createPendingAsset(owner)

    for (nextStatus in getStatusesLeadingTo(status)) {
      asset = entClient.assets
        .update(asset.id) {
          this.status = nextStatus
          if (nextStatus == AssetStatus.FAILED) {
            failureReason = AssetFailureReason.FILE_MISSING
          }
        }
        .saveAndLoad(setupContext)
        .getOrThrow()
    }

    return asset
  }

  fun createChunk(
    asset: Asset,
    position: Int = 0,
    pageNumber: Int = 1,
    content: String = "chunk $position",
    embedding: FloatArray = FloatArray(SchemaAssetChunk.EMBEDDING_DIMENSIONS) { 0.1f },
  ): AssetChunk {
    return entClient.assetChunks
      .create(
        position = position,
        pageNumber = pageNumber,
        content = content,
        embedding = PgVector.of(embedding),
        assetId = asset.id,
      )
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  private fun getStatusesLeadingTo(status: AssetStatus): List<AssetStatus> {
    return when (status) {
      AssetStatus.PENDING -> emptyList()
      AssetStatus.UPLOADED -> listOf(AssetStatus.UPLOADED)
      AssetStatus.FAILED -> listOf(AssetStatus.FAILED)
      AssetStatus.INGESTING -> listOf(AssetStatus.UPLOADED, AssetStatus.INGESTING)
      AssetStatus.INGESTED -> listOf(AssetStatus.UPLOADED, AssetStatus.INGESTING, AssetStatus.INGESTED)
      AssetStatus.INGESTION_FAILED ->
        listOf(AssetStatus.UPLOADED, AssetStatus.INGESTING, AssetStatus.INGESTION_FAILED)
    }
  }

  fun findAsset(asset: Asset): Asset? {
    return entClient.assets
      .findById(setupContext, asset.id)
      .getOrThrow()
  }

  fun holdRowLock(asset: Asset, whileLocked: () -> Unit) {
    entClient
      .withTransaction { tx ->
        tx.assets
          .query {
            where(Asset.id eq asset.id)
          }
          .forUpdate()
          .firstOrNull(setupContext)
          .orRollback()

        whileLocked()
      }
      .getOrThrow()
  }

  fun fetchChunksOf(asset: Asset): List<AssetChunk> {
    return entClient.assetChunks
      .query {
        where(AssetChunk.assetId eq asset.id)
        orderBy(AssetChunk.position.asc())
      }
      .all(setupContext)
      .getOrThrow()
  }

  fun findChunk(chunk: AssetChunk): AssetChunk? {
    return entClient.assetChunks
      .findById(setupContext, chunk.id)
      .getOrThrow()
  }

  fun fetchAssetsOf(owner: User): List<Asset> {
    return entClient.assets
      .query {
        where(Asset.userId eq owner.id)
      }
      .all(setupContext)
      .getOrThrow()
  }
}
