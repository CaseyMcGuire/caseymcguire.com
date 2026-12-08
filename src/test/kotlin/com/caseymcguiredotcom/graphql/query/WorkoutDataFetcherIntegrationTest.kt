package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.codegen.graphql.types.Exercise
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulExerciseMutationResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulWorkoutMutationResponse
import com.caseymcguiredotcom.codegen.graphql.types.Workout
import com.caseymcguiredotcom.codegen.graphql.types.WorkoutSet
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class WorkoutDataFetcherIntegrationTest @Autowired constructor(
  private val workoutDataFetcher: WorkoutDataFetcher,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWorkouts = TestWorkouts(entClient)

  @Test
  fun `workouts come back with their sets and each set's exercise`() {
    val admin = testUsers.logInAsAdmin()
    val exercise = testWorkouts.createExercise()
    val workout = testWorkouts.createWorkout(admin)
    val set = testWorkouts.createSet(workout, exercise)

    val workouts = workoutDataFetcher.getWorkouts()

    assertThat(workouts).containsExactly(
      Workout(
        id = workout.id.toString(),
        description = null,
        sets = listOf(
          WorkoutSet(
            id = set.id.toString(),
            numReps = set.numReps,
            weight = set.weight,
            exercise = Exercise(
              id = exercise.id.toString(),
              name = exercise.name,
            ),
          )
        ),
      )
    )
  }

  @Test
  fun `a workout by id comes back with its sets`() {
    val admin = testUsers.logInAsAdmin()
    val workout = testWorkouts.createWorkout(admin)
    val set = testWorkouts.createSet(workout, testWorkouts.createExercise())

    val foundWorkout = workoutDataFetcher.getWorkoutById(workout.id.toString())

    assertThat(foundWorkout?.id).isEqualTo(workout.id.toString())
    assertThat(foundWorkout?.sets?.map { it?.id }).containsExactly(set.id.toString())
  }

  @Test
  fun `workoutById returns null for a workout the viewer cannot load`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()

    assertThat(workoutDataFetcher.getWorkoutById(otherUsersWorkout.id.toString())).isNull()
  }

  @Test
  fun `workoutById rejects an id that is not a number`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { workoutDataFetcher.getWorkoutById("not-a-number") }
      .isInstanceOf(IllegalArgumentException::class.java)
  }

  @Test
  fun `exerciseByName returns null for an anonymous viewer`() {
    val exercise = testWorkouts.createExercise()

    assertThat(workoutDataFetcher.getExerciseByName(exercise.name)).isNull()
  }

  @Test
  fun `exerciseByName returns the exercise with that name to an admin`() {
    testUsers.logInAsAdmin()
    val exercise = testWorkouts.createExercise()

    assertThat(workoutDataFetcher.getExerciseByName(exercise.name)).isEqualTo(
      Exercise(
        id = exercise.id.toString(),
        name = exercise.name,
      )
    )
  }

  @Test
  fun `exercises lists every exercise for an admin`() {
    testUsers.logInAsAdmin()
    val firstExercise = testWorkouts.createExercise()
    val secondExercise = testWorkouts.createExercise()

    assertThat(workoutDataFetcher.getExercises()).contains(
      Exercise(
        id = firstExercise.id.toString(),
        name = firstExercise.name,
      ),
      Exercise(
        id = secondExercise.id.toString(),
        name = secondExercise.name,
      ),
    )
  }

  @Test
  fun `createWorkout returns the new workout with no sets`() {
    testUsers.logInAsAdmin()

    val response = workoutDataFetcher.createWorkout("Leg day")

    val createdWorkout = (response as SuccessfulWorkoutMutationResponse).workout
    assertThat(response.success).isTrue()
    assertThat(createdWorkout?.description).isEqualTo("Leg day")
    assertThat(createdWorkout?.sets).isEmpty()
  }

  @Test
  fun `createWorkout returns the failure response for a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = workoutDataFetcher.createWorkout("Leg day")

    assertThat(response).isEqualTo(WorkoutDataFetcher.DEFAULT_FAILED_WORKOUT_RESPONSE)
  }

  @Test
  fun `addWorkoutSet returns the workout with the new set`() {
    val admin = testUsers.logInAsAdmin()
    val workout = testWorkouts.createWorkout(admin)
    val exercise = testWorkouts.createExercise()

    val response = workoutDataFetcher.addWorkoutSet(
      workoutId = workout.id.toString(),
      exerciseId = exercise.id.toString(),
      description = "warm-up",
      numReps = 10,
      weight = 135,
    )

    val addedSet = (response as SuccessfulWorkoutMutationResponse).workout?.sets?.single()
    assertThat(addedSet?.numReps).isEqualTo(10)
    assertThat(addedSet?.weight).isEqualTo(135)
    assertThat(addedSet?.exercise?.name).isEqualTo(exercise.name)
  }

  @Test
  fun `addWorkoutSet returns the failure response for another user's workout`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val exercise = testWorkouts.createExercise()
    testUsers.logInAsAdmin()

    val response = workoutDataFetcher.addWorkoutSet(
      workoutId = otherUsersWorkout.id.toString(),
      exerciseId = exercise.id.toString(),
      description = "warm-up",
      numReps = 10,
      weight = 135,
    )

    assertThat(response).isEqualTo(WorkoutDataFetcher.DEFAULT_FAILED_WORKOUT_RESPONSE)
  }

  @Test
  fun `createExercise returns the new exercise`() {
    testUsers.logInAsAdmin()
    val name = testWorkouts.generateExerciseName()

    val response = workoutDataFetcher.createExercise(name)

    assertThat((response as SuccessfulExerciseMutationResponse).exercise.name).isEqualTo(name)
  }

  @Test
  fun `createExercise returns the failure response for a name that is taken`() {
    testUsers.logInAsAdmin()
    val existingExercise = testWorkouts.createExercise()

    val response = workoutDataFetcher.createExercise(existingExercise.name)

    assertThat(response).isEqualTo(WorkoutDataFetcher.DEFAULT_FAILED_EXERCISE_RESPONSE)
  }
}
