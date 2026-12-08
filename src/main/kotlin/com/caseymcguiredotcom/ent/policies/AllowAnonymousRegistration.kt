package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.UserWriteCandidate
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowAnonymousRegistration : PrivacyRule<AppViewer, ReadOnlyEntClient, UserWriteCandidate> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: UserWriteCandidate,
  ): PrivacyDecision {
    if (context.viewer is AppViewer.Anonymous && item.role == null) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
