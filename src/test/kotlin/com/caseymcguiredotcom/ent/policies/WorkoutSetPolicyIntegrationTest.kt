package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.WorkoutSet
import com.caseymcguiredotcom.ent.schema.ExerciseType
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.ent.schema.UnitOfMass
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.ReadResult
import entkt.runtime.result.deniedAsNull
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant

class WorkoutSetPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWorkouts = TestWorkouts(entClient)

  @Test
  fun `an admin can load a set of their own workout`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(admin), testWorkouts.createExercise())

    val loadedSet = entClient.workoutSets
      .findById(testUsers.viewerContextFor(admin), set.id)
      .getOrThrow()

    assertThat(loadedSet).isEqualTo(set)
  }

  @Test
  fun `an admin cannot load a set of another user's workout`() {
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(otherUser), testWorkouts.createExercise())
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.workoutSets.findById(testUsers.viewerContextFor(admin), set.id)

    assertDenied(result)
  }

  @Test
  fun `a user who is not an admin cannot load a set of their own workout`() {
    val user = testUsers.createUser(role = null)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(user), testWorkouts.createExercise())

    val result = entClient.workoutSets.findById(testUsers.viewerContextFor(user), set.id)

    assertDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a set`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(owner), testWorkouts.createExercise())

    val result = entClient.workoutSets.findById(ViewerContext.AsViewer<AppViewer>(AppViewer.Anonymous), set.id)

    assertDenied(result)
  }

  @Test
  fun `one read over several workouts allows only the sets of the viewer's workouts`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val exercise = testWorkouts.createExercise()
    val ownSet = testWorkouts.createSet(testWorkouts.createWorkout(admin), exercise)
    val otherUsersSet = testWorkouts.createSet(testWorkouts.createWorkout(otherUser), exercise)
    val secondOwnSet = testWorkouts.createSet(testWorkouts.createWorkout(admin), exercise)

    val sets = entClient.workoutSets
      .query {
        where(WorkoutSet.id `in` listOf(ownSet.id, otherUsersSet.id, secondOwnSet.id))
        orderBy(WorkoutSet.id.asc())
      }
      .all(testUsers.viewerContextFor(admin))
      .deniedAsNull()
      .getOrThrow()

    assertThat(sets).containsExactly(ownSet, null, secondOwnSet)
  }

  @Test
  fun `rejects a new set with no exercise`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val workout = testWorkouts.createWorkout(admin)
    val now = Instant.now()

    val result = entClient.workoutSets
      .create(
        exerciseType = ExerciseType.NULL,
        numReps = 8,
        weight = 100,
        unitOfMass = UnitOfMass.LB,
        createdAt = now,
        updatedAt = now,
        workoutId = workout.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertRejectedForItsExercise(result)
    assertThat(testWorkouts.fetchSets(workout)).isEmpty()
  }

  private fun assertRejectedForItsExercise(result: MutationResult<Unit>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly("exerciseId")
  }

  private fun assertDenied(result: ReadResult<WorkoutSet?>) {
    assertThat(result).isInstanceOf(ReadResult.Failed::class.java)
    assertThat((result as ReadResult.Failed).exception).isInstanceOf(EntPrivacyDeniedException::class.java)
  }
}
