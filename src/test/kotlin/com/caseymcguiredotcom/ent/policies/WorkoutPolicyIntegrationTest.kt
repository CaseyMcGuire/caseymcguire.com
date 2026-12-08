package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant

class WorkoutPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWorkouts = TestWorkouts(entClient)

  @Test
  fun `an admin can create and load their own workout`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val workout = saveWorkoutFor(admin, testUsers.viewerContextFor(admin)).getOrThrow()
    val loadedWorkout = entClient.workouts
      .findById(testUsers.viewerContextFor(admin), workout.id)
      .getOrThrow()

    assertThat(workout.userId).isEqualTo(admin.id)
    assertThat(loadedWorkout).isEqualTo(workout)
  }

  @Test
  fun `an admin cannot load another user's workout`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.workouts.findById(testUsers.viewerContextFor(admin), otherUsersWorkout.id)

    assertLoadDenied(result)
  }

  @Test
  fun `a user who is not an admin cannot create or load their own workout`() {
    val user = testUsers.createUser(role = null)
    val ownWorkout = testWorkouts.createWorkout(user)

    val createResult = saveWorkoutFor(user, testUsers.viewerContextFor(user))
    val loadResult = entClient.workouts.findById(testUsers.viewerContextFor(user), ownWorkout.id)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertThat(fetchWorkoutsOf(user.id)).containsExactly(ownWorkout)
  }

  @Test
  fun `an anonymous viewer cannot create or load a workout`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val workout = testWorkouts.createWorkout(owner)

    val createResult = saveWorkoutFor(owner, testUsers.anonymousViewerContext)
    val loadResult = entClient.workouts.findById(testUsers.anonymousViewerContext, workout.id)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertThat(fetchWorkoutsOf(owner.id)).containsExactly(workout)
  }

  @Test
  fun `nobody can change or delete a workout, not even the admin who owns it`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val workout = testWorkouts.createWorkout(admin)

    val changeResult = entClient.workouts
      .update(workout.id) {
        description = "changed"
      }
      .save(testUsers.viewerContextFor(admin))
    val deleteResult = entClient.workouts.deleteById(testUsers.viewerContextFor(admin), workout.id)

    assertWriteDenied(changeResult)
    assertWriteDenied(deleteResult)
    assertThat(fetchWorkoutsOf(admin.id)).containsExactly(workout)
  }

  @Test
  fun `an admin cannot create a workout for another user`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val now = Instant.now()

    val result = entClient.workouts
      .create(
        createdAt = now,
        updatedAt = now,
        userId = otherUser.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(fetchWorkoutsOf(otherUser.id)).isEmpty()
  }

  private fun saveWorkoutFor(owner: User, viewerContext: ViewerContext<AppViewer>): MutationResult<Workout> {
    val now = Instant.now()

    return entClient.workouts
      .create(
        createdAt = now,
        updatedAt = now,
        userId = owner.id,
      )
      .saveAndLoad(viewerContext)
  }

  private fun fetchWorkoutsOf(userId: Int): List<Workout> {
    return entClient.workouts
      .query {
        where(Workout.userId eq userId)
      }
      .all(ViewerContext.privacyBypass_DANGEROUS("test assertion"))
      .getOrThrow()
  }
}
