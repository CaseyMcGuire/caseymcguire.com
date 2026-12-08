package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Exercise
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.schema.ExerciseType
import com.caseymcguiredotcom.ent.schema.UnitOfMass
import com.caseymcguiredotcom.lib.Time
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Component

@Component
class WorkoutService(
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val time: Time
) {

  fun getWorkouts(): List<Workout> {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    return entClient.workouts
      .query {
        where(Workout.userId eq userId)
        orderBy(Workout.id.asc())
        loadSets {
          loadExercise()
        }
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getWorkoutById(id: Int): Workout? {
    return entClient.workouts
      .query {
        where(Workout.id eq id)
        loadSets {
          loadExercise()
        }
      }
      .firstOrNull(sessionService.getViewerContext())
      .visibleOrNull()
      .getOrThrow()
  }

  fun createWorkout(description: String?): Workout {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val now = time.now().toInstant()
    return entClient.workouts
      .create(
        createdAt = now,
        updatedAt = now,
        userId = userId,
      ) {
        this.description = description
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun addSet(
    workoutId: Int,
    exerciseId: Int,
    description: String,
    numReps: Int,
    weight: Int
  ): Workout {
    createSet(workoutId, exerciseId, description, numReps, weight)
    return getWorkoutById(workoutId)
      ?: throw EntityNotFoundException()
  }

  private fun createSet(
    workoutId: Int,
    exerciseId: Int,
    description: String,
    numReps: Int,
    weight: Int
  ) {
    val now = time.now().toInstant()
    entClient.workoutSets
      .create(
        exerciseType = ExerciseType.NULL,
        numReps = numReps,
        weight = weight,
        unitOfMass = UnitOfMass.LB,
        createdAt = now,
        updatedAt = now,
        workoutId = workoutId,
      ) {
        this.description = description
        this.exerciseId = exerciseId
      }
      .save(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun createExercise(name: String): Int {
    return entClient.exercises
      .create(name = name)
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrow()
      .id
  }

  fun getExerciseById(id: Int): Exercise? {
    return entClient.exercises
      .findById(sessionService.getViewerContext(), id)
      .visibleOrNull()
      .getOrThrow()
  }

  fun getExerciseByName(name: String): Exercise? {
    return entClient.exercises
      .query {
        where(Exercise.name eq name)
      }
      .firstOrNull(sessionService.getViewerContext())
      .visibleOrNull()
      .getOrThrow()
  }

  fun getExercises(): List<Exercise> {
    return entClient.exercises
      .query {
        orderBy(Exercise.id.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

}
