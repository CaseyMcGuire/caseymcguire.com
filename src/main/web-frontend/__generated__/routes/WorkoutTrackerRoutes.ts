// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { encodeRouteParam, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const WorkoutTrackerRoutes = {
  CreateExercise: routeWithoutParams("/workout_tracker/exercise/create", { applicationId: "workout_tracker", routeId: "CreateExercise", hasAccessHandler: false }),
  CreateWorkout: routeWithoutParams("/workout_tracker/workout/create", { applicationId: "workout_tracker", routeId: "CreateWorkout", hasAccessHandler: false }),
  ExerciseIndex: routeWithoutParams("/workout_tracker/exercise", { applicationId: "workout_tracker", routeId: "ExerciseIndex", hasAccessHandler: false }),
  UpdateWorkout: route(
    "/workout_tracker/workout/:id/update",
    (params: { id: string }) => `/workout_tracker/workout/${encodeRouteParam(params.id)}/update`,
    { applicationId: "workout_tracker", routeId: "UpdateWorkout", hasAccessHandler: false },
    [{ name: "id", optional: false }]
  ),
  ViewWorkout: route(
    "/workout_tracker/workout/:id",
    (params: { id: string }) => `/workout_tracker/workout/${encodeRouteParam(params.id)}`,
    { applicationId: "workout_tracker", routeId: "ViewWorkout", hasAccessHandler: false },
    [{ name: "id", optional: false }]
  ),
  ViewWorkouts: routeWithoutParams("/workout_tracker/workout", { applicationId: "workout_tracker", routeId: "ViewWorkouts", hasAccessHandler: false }),
  WorkoutHistory: routeWithoutParams("/workout_tracker/workout/history", { applicationId: "workout_tracker", routeId: "WorkoutHistory", hasAccessHandler: false }),
  WorkoutIndex: routeWithoutParams("/workout_tracker", { applicationId: "workout_tracker", routeId: "WorkoutIndex", hasAccessHandler: false }),
} as const;

export type WorkoutTrackerRoute = keyof typeof WorkoutTrackerRoutes;

/** Parsed context for CreateExercise; use this type on preload parameters. */
export type CreateExerciseContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.CreateExercise.parse>>;

/** Parsed context for CreateWorkout; use this type on preload parameters. */
export type CreateWorkoutContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.CreateWorkout.parse>>;

/** Parsed context for ExerciseIndex; use this type on preload parameters. */
export type ExerciseIndexContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.ExerciseIndex.parse>>;

/** Parsed context for UpdateWorkout; use this type on preload parameters. */
export type UpdateWorkoutContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.UpdateWorkout.parse>>;

/** Parsed context for ViewWorkout; use this type on preload parameters. */
export type ViewWorkoutContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.ViewWorkout.parse>>;

/** Parsed context for ViewWorkouts; use this type on preload parameters. */
export type ViewWorkoutsContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.ViewWorkouts.parse>>;

/** Parsed context for WorkoutHistory; use this type on preload parameters. */
export type WorkoutHistoryContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.WorkoutHistory.parse>>;

/** Parsed context for WorkoutIndex; use this type on preload parameters. */
export type WorkoutIndexContext = NonNullable<ReturnType<typeof WorkoutTrackerRoutes.WorkoutIndex.parse>>;
