package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowAiAgentViewer : PrivacyRule<AppViewer, ReadOnlyEntClient, Any?> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: Any?,
  ): PrivacyDecision {
    if (context.viewer is AppViewer.AiAgent) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
