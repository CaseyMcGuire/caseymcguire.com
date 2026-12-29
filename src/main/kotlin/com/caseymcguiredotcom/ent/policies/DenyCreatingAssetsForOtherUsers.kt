package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetWriteCandidate
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class DenyCreatingAssetsForOtherUsers : PrivacyRule<AppViewer, ReadOnlyEntClient, AssetWriteCandidate> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AssetWriteCandidate,
  ): PrivacyDecision {
    val viewer = context.viewer
    if (viewer is AppViewer.LoggedIn && viewer.userId == item.userId) {
      return PrivacyDecision.Continue
    }
    return PrivacyDecision.Deny("An asset can only be created for the signed-in user")
  }
}
