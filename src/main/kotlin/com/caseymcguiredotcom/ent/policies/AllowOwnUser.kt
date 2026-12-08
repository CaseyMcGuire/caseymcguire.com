package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.User
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class AllowOwnUser : PrivacyRule<AppViewer, ReadOnlyEntClient, User> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: User,
  ): PrivacyDecision {
    val viewer = context.viewer
    if (viewer is AppViewer.LoggedIn && viewer.userId == item.id) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
