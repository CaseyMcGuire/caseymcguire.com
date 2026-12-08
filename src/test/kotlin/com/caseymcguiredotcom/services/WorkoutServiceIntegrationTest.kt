package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.ExerciseType
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.ent.schema.UnitOfMass
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import entkt.runtime.query.requireLoaded
import entkt.runtime.result.EntConstraintViolationException
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder

class WorkoutServiceIntegrationTest @Autowired constructor(
  private val workoutService: WorkoutService,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWorkouts = TestWorkouts(entClient)

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `returns the viewer's workouts with their sets and exercises`() {
    val admin = logInAsAdmin()
    val exercise = testWorkouts.createExercise()
    val workout = testWorkouts.createWorkout(admin)
    val set = testWorkouts.createSet(workout, exercise)

    val workouts = workoutService.getWorkouts()

    assertThat(workouts.map { it.id }).containsExactly(workout.id)
    val loadedSets = workouts.single().edges.sets.requireLoaded()
    assertThat(loadedSets.map { it.id }).containsExactly(set.id)
    assertThat(loadedSets.single().edges.exercise.requireLoaded()).isEqualTo(exercise)
  }

  @Test
  fun `returns workouts oldest first`() {
    val admin = logInAsAdmin()
    val firstWorkout = testWorkouts.createWorkout(admin)
    val secondWorkout = testWorkouts.createWorkout(admin)

    val workouts = workoutService.getWorkouts()

    assertThat(workouts.map { it.id }).containsExactly(firstWorkout.id, secondWorkout.id)
  }

  @Test
  fun `leaves out other users' workouts`() {
    testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val admin = logInAsAdmin()
    val ownWorkout = testWorkouts.createWorkout(admin)

    val workouts = workoutService.getWorkouts()

    assertThat(workouts.map { it.id }).containsExactly(ownWorkout.id)
  }

  @Test
  fun `a user who is not an admin cannot read their own workouts`() {
    val user = testUsers.createUser(role = null)
    val workout = testWorkouts.createWorkout(user)
    testUsers.logInAs(user)

    assertThatThrownBy { workoutService.getWorkouts() }
      .isInstanceOf(EntPrivacyDeniedException::class.java)
    assertThat(workoutService.getWorkoutById(workout.id)).isNull()
  }

  @Test
  fun `a user who is not an admin and has no workouts gets an empty list`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(workoutService.getWorkouts()).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot list workouts`() {
    assertThatThrownBy { workoutService.getWorkouts() }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `finds a workout by id with its sets and exercises`() {
    val admin = logInAsAdmin()
    val exercise = testWorkouts.createExercise()
    val workout = testWorkouts.createWorkout(admin)
    val firstSet = testWorkouts.createSet(workout, exercise)
    val secondSet = testWorkouts.createSet(workout, exercise)

    val foundWorkout = workoutService.getWorkoutById(workout.id)

    assertThat(foundWorkout?.id).isEqualTo(workout.id)
    val loadedSets = foundWorkout!!.edges.sets.requireLoaded()
    assertThat(loadedSets.map { it.id }).containsExactly(firstSet.id, secondSet.id)
    assertThat(loadedSets.map { it.edges.exercise.requireLoaded() }).containsOnly(exercise)
  }

  @Test
  fun `returns null for a workout that does not exist`() {
    logInAsAdmin()

    assertThat(workoutService.getWorkoutById(Int.MAX_VALUE)).isNull()
  }

  @Test
  fun `another user's workout looks like one that does not exist`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    logInAsAdmin()

    assertThat(workoutService.getWorkoutById(otherUsersWorkout.id)).isNull()
  }

  @Test
  fun `an anonymous viewer cannot tell an existing workout or exercise from a missing one`() {
    val workout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val exercise = testWorkouts.createExercise()

    assertThat(workoutService.getWorkoutById(workout.id)).isNull()
    assertThat(workoutService.getWorkoutById(Int.MAX_VALUE)).isNull()
    assertThat(workoutService.getExerciseByName(exercise.name)).isNull()
    assertThat(workoutService.getExerciseByName(testWorkouts.generateExerciseName())).isNull()
    assertThat(workoutService.getExerciseById(exercise.id)).isNull()
    assertThat(workoutService.getExerciseById(Int.MAX_VALUE)).isNull()
  }

  @Test
  fun `an admin creates a workout for themselves`() {
    val admin = logInAsAdmin()

    val workout = workoutService.createWorkout("Leg day")

    assertThat(workout.userId).isEqualTo(admin.id)
    assertThat(workout.description).isEqualTo("Leg day")
    assertThat(workoutService.getWorkoutById(workout.id)?.id).isEqualTo(workout.id)
  }

  @Test
  fun `a user who is not an admin cannot create a workout`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThatThrownBy { workoutService.createWorkout("Leg day") }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }

  @Test
  fun `an anonymous viewer cannot create a workout`() {
    assertThatThrownBy { workoutService.createWorkout("Leg day") }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `adds a set in pounds to the viewer's workout`() {
    val admin = logInAsAdmin()
    val workout = testWorkouts.createWorkout(admin)
    val exercise = testWorkouts.createExercise()

    val updatedWorkout = workoutService.addSet(
      workoutId = workout.id,
      exerciseId = exercise.id,
      description = "warm-up",
      numReps = 10,
      weight = 135,
    )

    val addedSet = updatedWorkout.edges.sets.requireLoaded().single()
    assertThat(addedSet.description).isEqualTo("warm-up")
    assertThat(addedSet.numReps).isEqualTo(10)
    assertThat(addedSet.weight).isEqualTo(135)
    assertThat(addedSet.unitOfMass).isEqualTo(UnitOfMass.LB)
    assertThat(addedSet.exerciseType).isEqualTo(ExerciseType.NULL)
    assertThat(addedSet.edges.exercise.requireLoaded()).isEqualTo(exercise)
  }

  @Test
  fun `refuses to add a set to another user's workout`() {
    val otherUsersWorkout = testWorkouts.createWorkout(testUsers.createUser(role = Role.ADMIN))
    val exercise = testWorkouts.createExercise()
    logInAsAdmin()

    assertThatThrownBy { workoutService.addSet(otherUsersWorkout.id, exercise.id, "warm-up", 10, 135) }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThat(testWorkouts.fetchSets(otherUsersWorkout)).isEmpty()
  }

  @Test
  fun `refuses to add a set to a workout that does not exist`() {
    val exercise = testWorkouts.createExercise()
    logInAsAdmin()

    assertThatThrownBy { workoutService.addSet(Int.MAX_VALUE, exercise.id, "warm-up", 10, 135) }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }

  @Test
  fun `refuses to add a set for an exercise that does not exist`() {
    val admin = logInAsAdmin()
    val workout = testWorkouts.createWorkout(admin)

    assertThatThrownBy { workoutService.addSet(workout.id, Int.MAX_VALUE, "warm-up", 10, 135) }
      .isInstanceOf(EntConstraintViolationException::class.java)
    assertThat(testWorkouts.fetchSets(workout)).isEmpty()
  }

  @Test
  fun `an admin creates an exercise and finds it by id and by name`() {
    logInAsAdmin()
    val name = testWorkouts.generateExerciseName()

    val exerciseId = workoutService.createExercise(name)

    assertThat(workoutService.getExerciseById(exerciseId)?.name).isEqualTo(name)
    assertThat(workoutService.getExerciseByName(name)?.id).isEqualTo(exerciseId)
  }

  @Test
  fun `refuses a second exercise with the same name`() {
    logInAsAdmin()
    val existingExercise = testWorkouts.createExercise()

    assertThatThrownBy { workoutService.createExercise(existingExercise.name) }
      .isInstanceOf(EntValidationException::class.java)
  }

  @Test
  fun `lists exercises for an admin`() {
    logInAsAdmin()
    val exercise = testWorkouts.createExercise()

    assertThat(workoutService.getExercises()).contains(exercise)
  }

  @Test
  fun `returns null for an exercise name nobody has used`() {
    logInAsAdmin()

    assertThat(workoutService.getExerciseByName(testWorkouts.generateExerciseName())).isNull()
  }

  @Test
  fun `a user who is not an admin cannot create or read exercises`() {
    val exercise = testWorkouts.createExercise()
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThatThrownBy { workoutService.createExercise(testWorkouts.generateExerciseName()) }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThat(workoutService.getExerciseById(exercise.id)).isNull()
    assertThat(workoutService.getExerciseByName(exercise.name)).isNull()
    assertThatThrownBy { workoutService.getExercises() }
      .isInstanceOf(EntPrivacyDeniedException::class.java)
  }

  @Test
  fun `a user promoted to admin after signing in can use workouts`() {
    val promotedUser = testUsers.createUser(role = Role.ADMIN)
    testUsers.logInAs(promotedUser, sessionRole = null)

    val workout = workoutService.createWorkout("Leg day")

    assertThat(workoutService.getWorkouts().map { it.id }).containsExactly(workout.id)
  }

  @Test
  fun `an admin demoted after signing in cannot use workouts`() {
    val demotedUser = testUsers.createUser(role = null)
    testWorkouts.createWorkout(demotedUser)
    testUsers.logInAs(demotedUser, sessionRole = Role.ADMIN)

    assertThatThrownBy { workoutService.createWorkout("Leg day") }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThatThrownBy { workoutService.getWorkouts() }
      .isInstanceOf(EntPrivacyDeniedException::class.java)
  }

  private fun logInAsAdmin(): User {
    val admin = testUsers.createUser(role = Role.ADMIN)
    testUsers.logInAs(admin)
    return admin
  }
}
