package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.Workout
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class DenyLoadingOtherUsersWorkouts : PrivacyRule<AppViewer, ReadOnlyEntClient, Workout> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: Workout,
  ): PrivacyDecision {
    val viewer = context.viewer
    if (viewer is AppViewer.LoggedIn && viewer.userId == item.userId) {
      return PrivacyDecision.Continue
    }
    return PrivacyDecision.Deny("This workout belongs to another user")
  }
}
