package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Exercise
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.WorkoutSet
import com.caseymcguiredotcom.ent.schema.ExerciseType
import com.caseymcguiredotcom.ent.schema.UnitOfMass
import entkt.runtime.privacy.ViewerContext
import java.time.Instant
import java.util.UUID
import org.springframework.stereotype.Component

@Component
class TestWorkouts(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test workout setup")

  fun generateExerciseName(): String {
    return "exercise-${UUID.randomUUID()}"
  }

  fun createExercise(): Exercise {
    return entClient.exercises
      .create(name = generateExerciseName())
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createWorkout(owner: User): Workout {
    val now = Instant.now()
    return entClient.workouts
      .create(
        createdAt = now,
        updatedAt = now,
        userId = owner.id,
      )
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createSet(workout: Workout, exercise: Exercise): WorkoutSet {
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
        this.exerciseId = exercise.id
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun fetchSets(workout: Workout): List<WorkoutSet> {
    return entClient.workoutSets
      .query {
        where(WorkoutSet.workoutId eq workout.id)
      }
      .all(setupContext)
      .getOrThrow()
  }
}
