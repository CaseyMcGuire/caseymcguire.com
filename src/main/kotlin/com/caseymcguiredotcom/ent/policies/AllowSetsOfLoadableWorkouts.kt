package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.WorkoutSet
import entkt.runtime.privacy.BatchPrivacyRule
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.deniedAsNull
import entkt.runtime.rule.RuleBatch
import entkt.runtime.rule.RuleDecisions
import org.springframework.stereotype.Component

@Component
class AllowSetsOfLoadableWorkouts : BatchPrivacyRule<AppViewer, ReadOnlyEntClient, WorkoutSet> {
  override fun runBatch(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    batch: RuleBatch<WorkoutSet>,
  ): RuleDecisions<PrivacyDecision> {
    val loadableWorkoutIds = fetchLoadableWorkoutIds(context, batch)
    return batch.decideEach { set ->
      if (set.workoutId in loadableWorkoutIds) {
        PrivacyDecision.Allow
      } else {
        PrivacyDecision.Continue
      }
    }
  }

  private fun fetchLoadableWorkoutIds(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    sets: List<WorkoutSet>,
  ): Set<Int> {
    val workoutIds = sets.map { it.workoutId }.distinct()
    return context.client.workouts
      .query {
        where(Workout.id `in` workoutIds)
      }
      .all(context.viewerContext)
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()
      .map { it.id }
      .toSet()
  }
}
