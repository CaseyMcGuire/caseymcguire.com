package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WorkoutCreatePrivacyRule
import com.caseymcguiredotcom.ent.WorkoutWriteCandidate
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class DenyCreatingWorkoutsForOtherUsers : WorkoutCreatePrivacyRule {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: WorkoutWriteCandidate,
  ): PrivacyDecision {
    val viewer = context.viewer
    if (viewer is AppViewer.LoggedIn && viewer.userId == item.userId) {
      return PrivacyDecision.Continue
    }
    return PrivacyDecision.Deny("A workout can only be created for the signed-in user")
  }
}
