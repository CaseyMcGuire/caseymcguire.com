import type {RouteTarget} from "__generated__/routes/WorkoutTrackerRoutes";
import {useSpaNavigate} from "@spa-kit/react-router";
import * as React from "react";
import { Suspense } from "react";
import * as stylex from "@stylexjs/stylex";
import WorkoutSidebar, {
  WorkoutSidebarMenuId,
} from "./WorkoutSidebar";
import WorkoutTrackerButton from "./WorkoutTrackerButton";

import { WorkoutStyles } from "./WorkoutStyles.stylex";

type Props = {
  children: React.ReactNode;
  title?: string;
  titleLink?: RouteTarget;
  selectedMenuItemId: WorkoutSidebarMenuId;
};

const styles = stylex.create({
  pageContainer: {
    display: "flex",
    flexDirection: "row",
    backgroundColor: "rgb(249 250 251)",
    height: "100%",
  },
  contentsContainer: {
    display: "flex",
    height: "100%",
    width: "100%",
    marginLeft: WorkoutStyles.sidebarWidth,
    justifyContent: "center",
  },
  contents: {
    width: "100%",
    padding: 32,
    maxWidth: 1208,
  },
  titleContainer: {
    display: "flex",
    flexDirection: "row",
    justifyContent: "space-between",
    marginBottom: 8,
  },
  title: {
    fontSize: 32,
    fontWeight: 700,
  },
});

export default function WorkoutPage(props: Props) {
  return (
    <div sx={styles.pageContainer}>
      <WorkoutSidebar selectedMenuItemId={props.selectedMenuItemId} />
      <div sx={styles.contentsContainer}>
        <div sx={styles.contents}>
          <Suspense fallback={<div>Loading</div>}>
            {props.title && (
              <WorkoutTrackerPageHeader
                title={props.title}
                link={props.titleLink}
              />
            )}
            {props.children}
          </Suspense>
        </div>
      </div>
    </div>
  );
}

type WorkoutPageHeaderProps = {
  title: string;
  link?: RouteTarget | null;
};

function WorkoutTrackerPageHeader(props: WorkoutPageHeaderProps) {
  const navigate = useSpaNavigate();
  const { link } = props;

  return (
    <div sx={styles.titleContainer}>
      <span sx={styles.title}>{props.title}</span>
      {link && (
        <WorkoutTrackerButton
          text={"Create Exercise"}
          onClick={() => navigate(link)}
        />
      )}
    </div>
  );
}

