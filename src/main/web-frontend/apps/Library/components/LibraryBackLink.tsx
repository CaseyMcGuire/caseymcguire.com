import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {RouteTarget} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  backLink: {
    flexShrink: 0,
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
  },
});

type Props = {
  to: RouteTarget,
  label: string,
}

export default function LibraryBackLink(props: Props) {
  return (
    <SpaLink to={props.to} {...stylex.props(styles.backLink)}>
      ← {props.label}
    </SpaLink>
  )
}
