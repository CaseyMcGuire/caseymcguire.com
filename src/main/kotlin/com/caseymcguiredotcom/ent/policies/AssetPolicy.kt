package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class AssetPolicy(
  private val allowAiAgentViewer: AllowAiAgentViewer,
  private val allowIfAdmin: AllowIfAdmin,
  private val allowIfAssetOwner: AllowIfAssetOwner,
  private val allowIfUpdatedAssetOwner: AllowIfUpdatedAssetOwner,
  private val allowIfDeletedAssetOwner: AllowIfDeletedAssetOwner,
  private val denyCreatingAssetsForOtherUsers: DenyCreatingAssetsForOtherUsers,
  private val requireAdminViewer: RequireAdminViewer,
  private val assetDisplayNameIsValid: AssetDisplayNameIsValid,
  private val updatedAssetDisplayNameIsValid: UpdatedAssetDisplayNameIsValid,
  private val newAssetIsPending: NewAssetIsPending,
  private val assetStatusChangeIsAllowed: AssetStatusChangeIsAllowed,
  private val failureReasonMatchesAssetStatus: FailureReasonMatchesAssetStatus,
) : EntityPolicy<Asset, AssetPolicyScope> {
  override fun configure(scope: AssetPolicyScope) = scope.run {
    privacy {
      load(allowAiAgentViewer, allowIfAdmin, allowIfAssetOwner)
      create(denyCreatingAssetsForOtherUsers, requireAdminViewer)
      update(allowIfAdmin, allowIfUpdatedAssetOwner)
      delete(allowIfAdmin, allowIfDeletedAssetOwner)
    }
    validation {
      create(assetDisplayNameIsValid, newAssetIsPending)
      update(updatedAssetDisplayNameIsValid, assetStatusChangeIsAllowed, failureReasonMatchesAssetStatus)
    }
  }
}
