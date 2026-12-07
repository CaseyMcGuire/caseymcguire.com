package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ContextPrivacyRule
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class RequireAdminViewer : ContextPrivacyRule<AppViewer, ReadOnlyEntClient> {
  override fun run(context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>): PrivacyDecision {
    if (viewerIsAdmin(context)) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Deny("Admin access required")
  }

  private fun viewerIsAdmin(context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>): Boolean {
    val viewer = context.viewer
    if (viewer !is AppViewer.LoggedIn) {
      return false
    }
    val user = context.client.users
      .findById(context.viewerContext, viewer.userId)
      .getOrThrow()
    return user?.role == Role.ADMIN
  }
}
