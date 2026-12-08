package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WorkoutSetWriteCandidate
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Component

@Component
class AllowNewSetsOnLoadableWorkouts : PrivacyRule<AppViewer, ReadOnlyEntClient, WorkoutSetWriteCandidate> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: WorkoutSetWriteCandidate,
  ): PrivacyDecision {
    val loadableWorkout = context.client.workouts
      .findById(context.viewerContext, item.workoutId)
      .visibleOrNull()
      .getOrThrow()
    if (loadableWorkout != null) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
