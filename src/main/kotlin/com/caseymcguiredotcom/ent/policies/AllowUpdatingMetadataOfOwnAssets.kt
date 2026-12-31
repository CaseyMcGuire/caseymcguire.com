package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.DocumentMetadataUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Component

@Component
class AllowUpdatingMetadataOfOwnAssets : PrivacyRule<AppViewer, ReadOnlyEntClient, DocumentMetadataUpdateRuleInput> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: DocumentMetadataUpdateRuleInput,
  ): PrivacyDecision {
    val viewer = context.viewer
    val asset = context.client.assets
      .findById(context.viewerContext, item.before.assetId)
      .visibleOrNull()
      .getOrThrow()
    val isAssetOwner = viewer is AppViewer.LoggedIn && asset != null && viewer.userId == asset.userId

    if (isAssetOwner) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
