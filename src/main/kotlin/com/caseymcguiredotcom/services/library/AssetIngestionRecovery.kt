package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.runtime.privacy.ViewerContext
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

/** Requeues assets whose ingestion never started or was cut short by its worker stopping. */
@Component
class AssetIngestionRecovery(
  private val entClient: EntClient,
  private val assetIngestionQueue: AssetIngestionQueue,
) {
  companion object {
    private const val MINUTES_BETWEEN_SWEEPS = 5L
  }

  private val log = LoggerFactory.getLogger(AssetIngestionRecovery::class.java)

  private val recoveryContext: ViewerContext<AppViewer> =
    ViewerContext.privacyBypass_DANGEROUS("asset ingestion recovery")

  @Scheduled(fixedDelay = MINUTES_BETWEEN_SWEEPS, initialDelay = 1, timeUnit = TimeUnit.MINUTES)
  fun requeueUnfinishedIngestions() {
    resetIngestionsWithoutAWorker()
    queueUploadedAssets()
  }

  /**
   * A worker keeps its asset's row locked for as long as it is ingesting it, so an ingesting asset
   * whose row can be locked here has no worker.
   */
  fun resetIngestionsWithoutAWorker() {
    entClient
      .withTransaction { tx ->
        val assetsWithoutAWorker = tx.assets
          .query {
            where(Asset.status eq AssetStatus.INGESTING)
          }
          .forUpdate()
          .skipLocked()
          .all(recoveryContext)
          .orRollback()

        for (asset in assetsWithoutAWorker) {
          log.warn("Asset {} was being ingested by a worker that has stopped; it will be ingested again", asset.id)

          tx.assets
            .update(asset.id) {
              status = AssetStatus.UPLOADED
            }
            .save(recoveryContext)
            .orRollback()
        }
      }
      .getOrThrow()
  }

  fun queueUploadedAssets() {
    val uploadedAssets = entClient.assets
      .query {
        where(Asset.status eq AssetStatus.UPLOADED)
      }
      .all(recoveryContext)
      .getOrThrow()

    for (asset in uploadedAssets) {
      assetIngestionQueue.add(asset.id)
    }
  }
}
