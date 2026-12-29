package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AssetUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowIfUpdatedAssetOwner : PrivacyRule<AppViewer, ReadOnlyEntClient, AssetUpdateRuleInput> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AssetUpdateRuleInput,
  ): PrivacyDecision {
    val viewer = context.viewer
    val isAssetOwner = viewer is AppViewer.LoggedIn && viewer.userId == item.before.userId

    if (isAssetOwner) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
