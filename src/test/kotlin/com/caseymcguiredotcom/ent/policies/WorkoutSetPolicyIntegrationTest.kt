package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.WorkoutSet
import com.caseymcguiredotcom.ent.schema.ExerciseType
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.ent.schema.UnitOfMass
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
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

    assertLoadDenied(result)
  }

  @Test
  fun `a user who is not an admin cannot load a set of their own workout`() {
    val user = testUsers.createUser(role = null)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(user), testWorkouts.createExercise())

    val result = entClient.workoutSets.findById(testUsers.viewerContextFor(user), set.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a set`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val set = testWorkouts.createSet(testWorkouts.createWorkout(owner), testWorkouts.createExercise())

    val result = entClient.workoutSets.findById(testUsers.anonymousViewerContext, set.id)

    assertLoadDenied(result)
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
  fun `an admin can add a set to their own workout`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val workout = testWorkouts.createWorkout(admin)

    saveSetOn(workout, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testWorkouts.fetchSets(workout)).hasSize(1)
  }

  @Test
  fun `an admin cannot add a set to another user's workout`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = saveSetOn(otherUsersWorkout, testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(testWorkouts.fetchSets(otherUsersWorkout)).isEmpty()
  }

  @Test
  fun `a user who is not an admin cannot add a set to their own workout`() {
    val user = testUsers.createUser(role = null)
    val workout = testWorkouts.createWorkout(user)

    val result = saveSetOn(workout, testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testWorkouts.fetchSets(workout)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot add a set`() {
    val workout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))

    val result = saveSetOn(workout, testUsers.anonymousViewerContext)

    assertWriteDenied(result)
    assertThat(testWorkouts.fetchSets(workout)).isEmpty()
  }

  @Test
  fun `nobody can change or delete a set, not even the admin who owns the workout`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val workout = testWorkouts.createWorkout(admin)
    val set = testWorkouts.createSet(workout, testWorkouts.createExercise())

    val changeResult = entClient.workoutSets
      .update(set.id) {
        numReps = 12
      }
      .save(testUsers.viewerContextFor(admin))
    val deleteResult = entClient.workoutSets.deleteById(testUsers.viewerContextFor(admin), set.id)

    assertWriteDenied(changeResult)
    assertWriteDenied(deleteResult)
    assertThat(testWorkouts.fetchSets(workout)).containsExactly(set)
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

    assertRejectedForField(result, "exerciseId")
    assertThat(testWorkouts.fetchSets(workout)).isEmpty()
  }

  private fun saveSetOn(workout: Workout, viewerContext: ViewerContext<AppViewer>): MutationResult<Unit> {
    val exercise = testWorkouts.createExercise()
    val now = Instant.now()

    return entClient.workoutSets
      .create(
        exerciseType = ExerciseType.NULL,
        numReps = 8,
        weight = 100,
        unitOfMass = UnitOfMass.LB,
        createdAt = now,
        updatedAt = now,
        workoutId = workout.id,
      ) {
        exerciseId = exercise.id
      }
      .save(viewerContext)
  }
}
