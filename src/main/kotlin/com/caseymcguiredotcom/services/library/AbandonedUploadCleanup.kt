package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.runtime.privacy.ViewerContext
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit

/** Fails uploads that were started but never confirmed, and deletes any file they left in storage. */
@Component
class AbandonedUploadCleanup(
  private val entClient: EntClient,
  private val objectStorageService: ObjectStorageService,
) {
  companion object {
    val TIME_ALLOWED_FOR_AN_UPLOAD: Duration = Duration.ofHours(1)
    private const val MINUTES_BETWEEN_SWEEPS = 15L
  }

  private val log = LoggerFactory.getLogger(AbandonedUploadCleanup::class.java)

  private val cleanupContext: ViewerContext<AppViewer> =
    ViewerContext.privacyBypass_DANGEROUS("abandoned upload cleanup")

  @Scheduled(fixedDelay = MINUTES_BETWEEN_SWEEPS, initialDelay = 1, timeUnit = TimeUnit.MINUTES)
  fun failAbandonedUploads() {
    val startedBefore = Instant.now().minus(TIME_ALLOWED_FOR_AN_UPLOAD)

    val abandonedAssets = entClient.assets
      .query {
        where(Asset.status eq AssetStatus.PENDING)
        where(Asset.createdAt lt startedBefore)
      }
      .all(cleanupContext)
      .getOrThrow()

    for (asset in abandonedAssets) {
      log.warn("Asset {} was never confirmed as uploaded; marking it timed out", asset.id)

      objectStorageService.deleteObject(asset.storageBucket, asset.storageKey)

      entClient.assets
        .update(asset.id) {
          status = AssetStatus.FAILED
          failureReason = AssetFailureReason.TIMED_OUT
        }
        .save(cleanupContext)
        .getOrThrow()
    }
  }
}
