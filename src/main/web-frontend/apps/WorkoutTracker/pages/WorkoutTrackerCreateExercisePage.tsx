import {useSpaNavigate} from "@spa-kit/react-router";
import WorkoutPage from "../components/WorkoutPage";
import { WorkoutSidebarMenuId } from "apps/WorkoutTracker/components/WorkoutSidebar";
import React, { useState } from "react";
import { graphql, useMutation } from "react-relay";
import WorkoutTrackerInputField from "apps/WorkoutTracker/components/WorkoutTrackerInputField";

import WorkoutTrackerContainer from "apps/WorkoutTracker/components/WorkoutTrackerContainer";
import WorkoutTrackerButton from "apps/WorkoutTracker/components/WorkoutTrackerButton";
import {
  WorkoutTrackerCreateExercisePageMutation,
} from "__generated__/relay/WorkoutTrackerCreateExercisePageMutation.graphql";
import * as stylex from "@stylexjs/stylex";
import {WorkoutTrackerRoutes} from "__generated__/routes/WorkoutTrackerRoutes";

type WorkoutTrackerCreateExercisePageState = {
  exerciseName: string | null;
};

const styles = stylex.create({
  exerciseNameContainer: {
    marginBottom: 12,
  },
});

export default function WorkoutTrackerCreateExercisePage() {
  const [state, setState] = useState<WorkoutTrackerCreateExercisePageState>({
    exerciseName: null,
  });
  const navigate = useSpaNavigate();

  const [commit, isInFlight] =
    useMutation<WorkoutTrackerCreateExercisePageMutation>(
      graphql`
        mutation WorkoutTrackerCreateExercisePageMutation($name: String) {
          createExercise(name: $name) {
            success
            ... on SuccessfulExerciseMutationResponse {
              exercise {
                id
              }
            }
            ... on FailedExerciseMutationResponse {
              userFacingErrorMessage
            }
          }
        }
      `
    );

  const handleNameChange = (name: string) => {
    setState((prev) => ({
      ...prev,
      exerciseName: name,
    }));
  };

  const saveExercise = () => {
    commit({
      variables: {
        name: state.exerciseName,
      },
      onCompleted(data) {
        navigate(WorkoutTrackerRoutes.ExerciseIndex());
      },
    });
  };

  return (
    <WorkoutPage
      title={"Create Exercise"}
      selectedMenuItemId={WorkoutSidebarMenuId.EXERCISES}
    >
      <WorkoutTrackerContainer>
        <div sx={styles.exerciseNameContainer}>
          <WorkoutTrackerInputField
            label={"exerciseName"}
            name={"Exercise Name"}
            handleTextChange={handleNameChange}
          />
        </div>
        <WorkoutTrackerButton text={"Save"} onClick={saveExercise} />
      </WorkoutTrackerContainer>
    </WorkoutPage>
  );
}
