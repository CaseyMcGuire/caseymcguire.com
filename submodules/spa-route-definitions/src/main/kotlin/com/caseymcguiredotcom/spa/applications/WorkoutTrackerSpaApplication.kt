package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.route

object WorkoutTrackerSpaApplication : SinglePageApplicationDefinition {
  override val id = "workout_tracker"
  override val name = "Workout Tracker"
  override val urlPrefix = "workout_tracker"
  override val appRootPath = "./src/main/web-frontend/apps/WorkoutTracker/WorkoutTrackerRoot"
  override val routes = listOf(
    route("", "WorkoutIndex"),
    route("workout", "ViewWorkouts"),
    route("workout/{id:\\d+}", "ViewWorkout"),
    route("workout/create", "CreateWorkout"),
    route("workout/{id}/update", "UpdateWorkout"),
    route("exercise", "ExerciseIndex"),
    route("exercise/create", "CreateExercise"),
    route("workout/history", "WorkoutHistory")
  )
}
