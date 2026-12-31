package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetFileType
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.SessionService
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.TransactionResult
import entkt.runtime.result.visibleOrNull
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AssetService(
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val objectStorageService: ObjectStorageService,
  private val eventPublisher: ApplicationEventPublisher,
) {
  companion object {
    const val MAX_FILE_SIZE_IN_BYTES = 50L * 1024 * 1024
    private const val PDF_CONTENT_TYPE = "application/pdf"
    private val CHARACTERS_UNSAFE_IN_A_STORAGE_KEY = Regex("[^A-Za-z0-9._-]")
  }

  private val log = LoggerFactory.getLogger(AssetService::class.java)

  fun createPendingUpload(fileName: String): PendingAssetUpload {
    val userId = getLoggedInUserId()
    val storageBucket = objectStorageService.getBucketForNewUploads()
    val storageKey = buildStorageKey(userId, fileName)

    val viewerContext = sessionService.getViewerContext()

    val asset = entClient
      .withTransaction { tx ->
        val asset = tx.assets
          .create(
            fileName = fileName,
            storageBucket = storageBucket,
            storageKey = storageKey,
            status = AssetStatus.PENDING,
            userId = userId,
          )
          .saveAndLoad(viewerContext)
          .orRollback()

        tx.documentMetadata
          .create(
            displayName = fileName,
            assetId = asset.id,
          )
          .save(viewerContext)
          .orRollback()

        asset
      }
      .getOrThrowAppException()

    return PendingAssetUpload(fetchAsset(asset.id), objectStorageService.buildUploadUrl(storageBucket, storageKey))
  }

  fun confirmUpload(assetId: Long): Asset {
    getLoggedInUserId()
    val asset = findAsset(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    if (asset.status != AssetStatus.PENDING) {
      return asset
    }

    val storedObject = objectStorageService.findStoredObject(asset.storageBucket, asset.storageKey)
    if (storedObject == null) {
      log.warn("Asset {} was reported as uploaded, but no file is stored under {}", asset.id, asset.storageKey)
      return markFailed(asset, AssetFailureReason.FILE_MISSING)
    }

    val failureReason = findReasonToRejectUploadedFile(storedObject)
    if (failureReason != null) {
      log.warn(
        "Asset {} was rejected as {}: its content type is {} and it is {} bytes",
        asset.id,
        failureReason,
        storedObject.contentType,
        storedObject.sizeInBytes,
      )
      objectStorageService.deleteObject(asset.storageBucket, asset.storageKey)
      return markFailed(asset, failureReason)
    }

    val uploadedAsset = entClient.assets
      .update(asset.id) {
        status = AssetStatus.UPLOADED
        sizeInBytes = storedObject.sizeInBytes
        fileType = AssetFileType.PDF
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()

    eventPublisher.publishEvent(AssetUploadedEvent(uploadedAsset.id))

    return fetchAsset(uploadedAsset.id)
  }

  fun fetchAssetsOfCurrentUser(afterAssetId: Long?, limit: Int): List<Asset> {
    val userId = getLoggedInUserId()

    return entClient.assets
      .query {
        where(Asset.userId eq userId)
        // Only assets that are documents: those with a metadata row. The block is empty because any row counts.
        where(Asset.metadata.has {})
        if (afterAssetId != null) {
          where(Asset.id lt afterAssetId)
        }
        orderBy(Asset.id.desc())
        limit(limit)
        loadMetadata()
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun fetchAssetsOfAllUsers(afterAssetId: Long?, limit: Int): List<Asset> {
    return entClient.assets
      .query {
        // Only assets that are documents: those with a metadata row. The block is empty because any row counts.
        where(Asset.metadata.has {})
        if (afterAssetId != null) {
          where(Asset.id lt afterAssetId)
        }
        orderBy(Asset.id.desc())
        limit(limit)
        loadMetadata()
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun fetchChunks(assetId: Long, fromPosition: Int, limit: Int): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        where(AssetChunk.position gte fromPosition)
        orderBy(AssetChunk.position.asc())
        limit(limit)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  // Loads every chunk of the asset and matches in Kotlin, because entkt can only match text with its case.
  fun fetchChunksContaining(assetId: Long, text: String): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        orderBy(AssetChunk.position.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
      .filter { it.content.contains(text, ignoreCase = true) }
  }

  fun findAsset(assetId: Long): Asset? {
    return entClient.assets
      .query {
        where(Asset.id eq assetId)
        loadMetadata()
      }
      .firstOrNull(sessionService.getViewerContext())
      .visibleOrNull()
      .getOrThrow()
  }

  fun findViewUrl(assetId: Long): String? {
    val asset = findAsset(assetId)
      ?: return null

    if (!hasFileInStorage(asset)) {
      return null
    }

    return objectStorageService.buildDownloadUrl(asset.storageBucket, asset.storageKey)
  }

  // Loads a chunk only to learn that one exists, because entkt has no existence query yet.
  fun hasSearchableText(assetId: Long): Boolean {
    val anyChunk = entClient.assetChunks
      .query {
        where(AssetChunk.assetId eq assetId)
        limit(1)
      }
      .firstOrNull(sessionService.getViewerContext())
      .getOrThrow()

    return anyChunk != null
  }

  fun updateAsset(assetId: Long, changes: List<AssetChange>): Asset {
    getLoggedInUserId()
    val asset = findAsset(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    requireEachFieldChangedOnce(changes)

    if (changes.isEmpty()) {
      return asset
    }

    entClient.documentMetadata
      .update(asset.getLoadedMetadata().id) {
        for (change in changes) {
          when (change) {
            is AssetChange.SetDisplayName -> displayName = change.displayName.trim()
          }
        }
      }
      .save(sessionService.getViewerContext())
      .getOrThrowAppException()

    return fetchAsset(asset.id)
  }

  private fun requireEachFieldChangedOnce(changes: List<AssetChange>) {
    val hasTwoChangesToOneField = changes.groupBy { it::class }.any { it.value.size > 1 }

    if (hasTwoChangesToOneField) {
      throw InvalidInputException("A field can be changed only once in a save")
    }
  }

  fun deleteAsset(assetId: Long) {
    getLoggedInUserId()
    val asset = findAsset(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    if (asset.status == AssetStatus.INGESTING) {
      throw AssetBeingIngestedException()
    }

    objectStorageService.deleteObject(asset.storageBucket, asset.storageKey)

    entClient.assets
      .deleteById(sessionService.getViewerContext(), asset.id)
      .getOrThrowAppException()
  }

  private fun hasFileInStorage(asset: Asset): Boolean {
    return when (asset.status) {
      AssetStatus.PENDING,
      AssetStatus.FAILED -> false

      AssetStatus.UPLOADED,
      AssetStatus.INGESTING,
      AssetStatus.INGESTED,
      AssetStatus.INGESTION_FAILED -> true
    }
  }

  private fun getLoggedInUserId(): Int {
    return sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
  }

  private fun buildStorageKey(userId: Int, fileName: String): String {
    val safeFileName = fileName
      .replace(CHARACTERS_UNSAFE_IN_A_STORAGE_KEY, "_")
      .ifBlank { "file" }

    return "assets/$userId/${UUID.randomUUID()}/$safeFileName"
  }

  private fun findReasonToRejectUploadedFile(storedObject: StoredObject): AssetFailureReason? {
    if (storedObject.contentType != PDF_CONTENT_TYPE) {
      return AssetFailureReason.NOT_A_PDF
    }

    if (storedObject.sizeInBytes > MAX_FILE_SIZE_IN_BYTES) {
      return AssetFailureReason.TOO_LARGE
    }

    return null
  }

  private fun markFailed(asset: Asset, reason: AssetFailureReason): Asset {
    entClient.assets
      .update(asset.id) {
        status = AssetStatus.FAILED
        failureReason = reason
      }
      .save(sessionService.getViewerContext())
      .getOrThrowAppException()

    return fetchAsset(asset.id)
  }

  private fun fetchAsset(assetId: Long): Asset {
    return findAsset(assetId)
      ?: error("Asset $assetId cannot be loaded by the viewer who just changed it")
  }

  private fun <T> MutationResult<T>.getOrThrowAppException(): T {
    if (this is MutationResult.Failed) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun <T> TransactionResult<T>.getOrThrowAppException(): T {
    if (this is TransactionResult.Failed) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun toAppException(exception: Exception): Exception {
    return when (exception) {
      is EntMutationPrivacyDeniedException -> PermissionDeniedException("Admin access required")
      is EntValidationException -> exception.violations.first().let { InvalidInputException(it.message, it.field) }
      else -> exception
    }
  }
}
