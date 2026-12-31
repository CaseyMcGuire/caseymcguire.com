package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.EntTransactionClient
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
    private val CHARACTERS_UNSAFE_IN_A_STORAGE_KEY = Regex("[^A-Za-z0-9._-]")
  }

  private val log = LoggerFactory.getLogger(AssetService::class.java)

  fun createPendingAsset(tx: EntTransactionClient, fileName: String): MutationResult<Asset> {
    val userId = getLoggedInUserId()
    val storageBucket = objectStorageService.getBucketForNewUploads()

    return tx.assets
      .create(
        fileName = fileName,
        storageBucket = storageBucket,
        storageKey = buildStorageKey(userId, fileName),
        status = AssetStatus.PENDING,
        userId = userId,
      )
      .saveAndLoad(sessionService.getViewerContext())
  }

  fun buildUploadUrl(asset: Asset): String {
    return objectStorageService.buildUploadUrl(asset.storageBucket, asset.storageKey)
  }

  fun confirmUpload(assetId: Long, acceptedFileType: AssetFileType): Asset {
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

    val failureReason = findReasonToRejectUploadedFile(storedObject, acceptedFileType)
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
        fileType = acceptedFileType
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()

    eventPublisher.publishEvent(AssetUploadedEvent(uploadedAsset.id))

    return uploadedAsset
  }

  fun findAsset(assetId: Long): Asset? {
    return entClient.assets
      .findById(sessionService.getViewerContext(), assetId)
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

  private fun findReasonToRejectUploadedFile(
    storedObject: StoredObject,
    acceptedFileType: AssetFileType,
  ): AssetFailureReason? {
    if (storedObject.contentType != getContentType(acceptedFileType)) {
      return AssetFailureReason.NOT_A_PDF
    }

    if (storedObject.sizeInBytes > MAX_FILE_SIZE_IN_BYTES) {
      return AssetFailureReason.TOO_LARGE
    }

    return null
  }

  private fun getContentType(fileType: AssetFileType): String {
    return when (fileType) {
      AssetFileType.PDF -> "application/pdf"
    }
  }

  private fun markFailed(asset: Asset, reason: AssetFailureReason): Asset {
    return entClient.assets
      .update(asset.id) {
        status = AssetStatus.FAILED
        failureReason = reason
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()
  }

  private fun <T> MutationResult<T>.getOrThrowAppException(): T {
    if (this is MutationResult.Failed) {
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
