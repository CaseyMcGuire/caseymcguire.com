// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

type SpaRouteIds = { applicationId: string; routeId: string };

function routeWithoutParams(path: string, ids: SpaRouteIds) {
  return Object.assign(() => path, { path, ...ids });
}

type RouteParamValue = string | number;

function encodeRouteParam(value: RouteParamValue): string {
  return encodeURIComponent(String(value));
}

function route<TParams extends object>(path: string, buildPath: (params: TParams) => string, ids: SpaRouteIds) {
  return Object.assign(buildPath, { path, ...ids });
}

export const WorkoutTrackerRoutes = {
  CreateExercise: routeWithoutParams("/workout_tracker/exercise/create", { applicationId: "workout_tracker", routeId: "CreateExercise" }),
  CreateWorkout: routeWithoutParams("/workout_tracker/workout/create", { applicationId: "workout_tracker", routeId: "CreateWorkout" }),
  ExerciseIndex: routeWithoutParams("/workout_tracker/exercise", { applicationId: "workout_tracker", routeId: "ExerciseIndex" }),
  UpdateWorkout: route(
    "/workout_tracker/workout/:id/update",
    (params: { id: number }) => `/workout_tracker/workout/${encodeRouteParam(params.id)}/update`,
    { applicationId: "workout_tracker", routeId: "UpdateWorkout" }
  ),
  ViewWorkout: route(
    "/workout_tracker/workout/:id",
    (params: { id: number }) => `/workout_tracker/workout/${encodeRouteParam(params.id)}`,
    { applicationId: "workout_tracker", routeId: "ViewWorkout" }
  ),
  ViewWorkouts: routeWithoutParams("/workout_tracker/workout", { applicationId: "workout_tracker", routeId: "ViewWorkouts" }),
  WorkoutHistory: routeWithoutParams("/workout_tracker/workout/history", { applicationId: "workout_tracker", routeId: "WorkoutHistory" }),
  WorkoutIndex: routeWithoutParams("/workout_tracker", { applicationId: "workout_tracker", routeId: "WorkoutIndex" }),
} as const;

export type WorkoutTrackerRoute = keyof typeof WorkoutTrackerRoutes;
