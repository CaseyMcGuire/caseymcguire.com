package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Exercise
import com.caseymcguiredotcom.ent.ExercisePolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class ExercisePolicy(
  private val requireAdminViewer: RequireAdminViewer,
  private val uniqueExerciseName: UniqueExerciseName,
) : EntityPolicy<Exercise, ExercisePolicyScope> {
  override fun configure(scope: ExercisePolicyScope) = scope.run {
    privacy {
      load(requireAdminViewer)
      create(requireAdminViewer)
    }
    validation {
      create(uniqueExerciseName)
    }
  }
}
