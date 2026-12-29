package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.runtime.privacy.ViewerContext
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class TestAssets(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test asset setup")

  fun createPendingAsset(owner: User): Asset {
    return entClient.assets
      .create(
        displayName = "report.pdf",
        storageBucket = "test-bucket",
        storageKey = "assets/${owner.id}/${UUID.randomUUID()}/report.pdf",
        status = AssetStatus.PENDING,
        userId = owner.id,
      )
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createAssetWithStatus(owner: User, status: AssetStatus): Asset {
    val pendingAsset = createPendingAsset(owner)
    if (status == AssetStatus.PENDING) {
      return pendingAsset
    }

    return entClient.assets
      .update(pendingAsset.id) {
        this.status = status
        if (status == AssetStatus.FAILED) {
          failureReason = AssetFailureReason.FILE_MISSING
        }
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun findAsset(asset: Asset): Asset? {
    return entClient.assets
      .findById(setupContext, asset.id)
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
