package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.BatchPrivacyRule
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.privacy.allowAll
import entkt.runtime.privacy.denyAll
import entkt.runtime.rule.RuleBatch
import entkt.runtime.rule.RuleDecisions
import org.springframework.stereotype.Component

@Component
class RequireAdminViewer : BatchPrivacyRule<AppViewer, ReadOnlyEntClient, Any?> {
  override fun runBatch(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    batch: RuleBatch<Any?>,
  ): RuleDecisions<PrivacyDecision> {
    if (viewerIsAdmin(context)) {
      return batch.allowAll()
    }
    return batch.denyAll("Admin access required")
  }
}
