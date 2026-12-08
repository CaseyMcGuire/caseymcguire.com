package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.WorkoutSet
import com.caseymcguiredotcom.ent.WorkoutSetPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class WorkoutSetPolicy(
  private val allowSetsOfLoadableWorkouts: AllowSetsOfLoadableWorkouts,
  private val allowNewSetsOnLoadableWorkouts: AllowNewSetsOnLoadableWorkouts,
  private val newSetHasExercise: NewSetHasExercise,
) : EntityPolicy<WorkoutSet, WorkoutSetPolicyScope> {
  override fun configure(scope: WorkoutSetPolicyScope) = scope.run {
    privacy {
      load(allowSetsOfLoadableWorkouts)
      create(allowNewSetsOnLoadableWorkouts)
    }
    validation {
      create(newSetHasExercise)
    }
  }
}
