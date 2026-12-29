package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AssetDeleteRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowIfDeletedAssetOwner : PrivacyRule<AppViewer, ReadOnlyEntClient, AssetDeleteRuleInput> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AssetDeleteRuleInput,
  ): PrivacyDecision {
    val viewer = context.viewer
    val isAssetOwner = viewer is AppViewer.LoggedIn && viewer.userId == item.entity.userId

    if (isAssetOwner) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
