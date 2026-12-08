package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWorkouts
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Exercise
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class ExercisePolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWorkouts = TestWorkouts(entClient)

  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test exercise assertion")

  @Test
  fun `an admin can create and load an exercise`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val name = testWorkouts.generateExerciseName()

    val exercise = entClient.exercises
      .create(name = name)
      .saveAndLoad(adminContext)
      .getOrThrow()
    val loadedExercise = entClient.exercises
      .findById(adminContext, exercise.id)
      .getOrThrow()

    assertThat(exercise.name).isEqualTo(name)
    assertThat(loadedExercise).isEqualTo(exercise)
  }

  @Test
  fun `a user who is not an admin cannot create or load an exercise`() {
    val userContext = testUsers.viewerContextFor(testUsers.createUser(role = null))
    val existingExercise = testWorkouts.createExercise()
    val name = testWorkouts.generateExerciseName()

    val createResult = entClient.exercises
      .create(name = name)
      .save(userContext)
    val loadResult = entClient.exercises.findById(userContext, existingExercise.id)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertThat(fetchExercisesNamed(name)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot create or load an exercise`() {
    val existingExercise = testWorkouts.createExercise()
    val name = testWorkouts.generateExerciseName()

    val createResult = entClient.exercises
      .create(name = name)
      .save(testUsers.anonymousViewerContext)
    val loadResult = entClient.exercises.findById(testUsers.anonymousViewerContext, existingExercise.id)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertThat(fetchExercisesNamed(name)).isEmpty()
  }

  @Test
  fun `rejects a second exercise with the same name`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val existingExercise = testWorkouts.createExercise()

    val result = entClient.exercises
      .create(name = existingExercise.name)
      .save(adminContext)

    assertRejectedForField(result, "name")
    assertThat(fetchExercisesNamed(existingExercise.name)).containsExactly(existingExercise)
  }

  @Test
  fun `nobody can rename or delete an exercise, not even an admin`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val exercise = testWorkouts.createExercise()

    val renameResult = entClient.exercises
      .update(exercise.id) {
        name = testWorkouts.generateExerciseName()
      }
      .save(adminContext)
    val deleteResult = entClient.exercises.deleteById(adminContext, exercise.id)

    assertWriteDenied(renameResult)
    assertWriteDenied(deleteResult)
    assertThat(fetchExercisesNamed(exercise.name)).containsExactly(exercise)
  }

  private fun fetchExercisesNamed(name: String): List<Exercise> {
    return entClient.exercises
      .query {
        where(Exercise.name eq name)
      }
      .all(setupContext)
      .getOrThrow()
  }
}
