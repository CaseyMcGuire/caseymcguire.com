package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowIfAssetOwner : PrivacyRule<AppViewer, ReadOnlyEntClient, Asset> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: Asset,
  ): PrivacyDecision {
    val viewer = context.viewer
    val isAssetOwner = viewer is AppViewer.LoggedIn && viewer.userId == item.userId

    if (isAssetOwner) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
