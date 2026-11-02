import {SpaLink} from "@spa-kit/react-router";
import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {CaseyMcGuireRoutes} from "__generated__/routes/CaseyMcGuireRoutes";

const styles = stylex.create({
  paginationPanel: {
    display: 'flex',
    flexDirection: 'row',
    justifyContent: 'space-around',
    fontSize: 25,
    width: '100%',

    '@media (max-width: 600px)': {
      width: 300,
    },
  },

  postsContainer: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
  },

  hideArrow: {
    visibility: 'hidden',
  },
});

type Props = {
  pageNumber: number,
  hasNextPage: boolean,
  hasPreviousPage: boolean
}

export default function PaginationPanel(props: Props) {
  const disableRight = !props.hasNextPage;
  const disableLeft = !props.hasPreviousPage;
  return (
    <div sx={styles.paginationPanel}>
      <div sx={disableLeft && styles.hideArrow}>
        <SpaLink to={CaseyMcGuireRoutes.ViewPostsPage({ id: String(props.pageNumber - 1) })}>&lsaquo;</SpaLink>
      </div>
      <div>{props.pageNumber}</div>
      <div sx={disableRight && styles.hideArrow}>
        <SpaLink to={CaseyMcGuireRoutes.ViewPostsPage({ id: String(props.pageNumber + 1) })}>&rsaquo;</SpaLink>
      </div>
    </div>
  );
}
