package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.WorkoutPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class WorkoutPolicy(
  private val denyLoadingOtherUsersWorkouts: DenyLoadingOtherUsersWorkouts,
  private val denyCreatingWorkoutsForOtherUsers: DenyCreatingWorkoutsForOtherUsers,
  private val requireAdminViewer: RequireAdminViewer,
) : EntityPolicy<Workout, WorkoutPolicyScope> {
  override fun configure(scope: WorkoutPolicyScope) = scope.run {
    privacy {
      load(denyLoadingOtherUsersWorkouts, requireAdminViewer)
      create(denyCreatingWorkoutsForOtherUsers, requireAdminViewer)
    }
  }
}
