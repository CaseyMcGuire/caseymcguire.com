import {createSpaRouter} from "@spa-kit/react-router";
import {spaRouteDecisionMiddleware} from "utils/SpaRouting";
import {RouterProvider} from "react-router";
import * as React from "react";
import {WorkoutTrackerHomePage} from "apps/WorkoutTracker/pages/WorkoutTrackerHomePage";
import WorkoutTrackerCreateWorkoutPage from "apps/WorkoutTracker/pages/WorkoutTrackerCreateWorkoutPage";
import WorkoutTrackerShowWorkoutPage from "apps/WorkoutTracker/pages/WorkoutTrackerShowWorkoutPage/WorkoutTrackerShowWorkoutPage";
import WorkoutTrackerExerciseIndexPage from "apps/WorkoutTracker/pages/WorkoutTrackerExercisesIndexPage";
import WorkoutTrackerCreateExercisePage from "apps/WorkoutTracker/pages/WorkoutTrackerCreateExercisePage";
import {renderComponent} from "utils/ReactPageUtils";
import PageWrapper from "components/PageWrapper/PageWrapper";
import {WorkoutTrackerRoutes} from "__generated__/routes/WorkoutTrackerRoutes";

const router = createSpaRouter(WorkoutTrackerRoutes, {
  WorkoutIndex: { render: () => <WorkoutTrackerHomePage text="Home" /> },
  ViewWorkouts: { render: () => <WorkoutTrackerHomePage text="Workouts" /> },
  CreateWorkout: { render: () => <WorkoutTrackerCreateWorkoutPage /> },
  ExerciseIndex: { render: () => <WorkoutTrackerExerciseIndexPage /> },
  CreateExercise: { render: () => <WorkoutTrackerCreateExercisePage /> },
  ViewWorkout: { render: context => <WorkoutTrackerShowWorkoutPage {...context} /> },
  UpdateWorkout: { render: () => <WorkoutTrackerHomePage text="Workout History" /> },
  WorkoutHistory: { render: () => <WorkoutTrackerHomePage text="Workout History" /> },
}, {
  sharedMiddleware: [spaRouteDecisionMiddleware],
});

renderComponent(
  <PageWrapper fallbackComponent={<div>Loading</div>}>
    <RouterProvider router={router} />
  </PageWrapper>
);
