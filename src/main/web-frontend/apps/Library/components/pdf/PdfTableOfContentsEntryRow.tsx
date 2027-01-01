import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";

const INDENT_PER_LEVEL = 16

const styles = stylex.create({
  entry: (level: number) => ({
    display: 'block',
    width: '100%',
    paddingVertical: 6,
    paddingRight: 12,
    paddingLeft: 12 + level * INDENT_PER_LEVEL,
    borderWidth: 0,
    backgroundColor: 'transparent',
    fontFamily: 'inherit',
    fontSize: 'inherit',
    lineHeight: 1.35,
    color: '#262626',
    textAlign: 'left',
    boxSizing: 'border-box',
  }),
  entryWithPage: {
    cursor: 'pointer',
    ':hover': {
      backgroundColor: '#F5F5F5',
    },
  },
});

type Props = {
  entry: TableOfContentsEntry,
  level: number,
  onJumpToPage: (pageNumber: number) => void,
}

export default function PdfTableOfContentsEntryRow(props: Props) {
  const {pageNumber} = props.entry

  if (pageNumber == null) {
    return <div sx={styles.entry(props.level)}>{props.entry.title}</div>
  }

  return (
    <button
      type="button"
      sx={[styles.entry(props.level), styles.entryWithPage]}
      onClick={() => props.onJumpToPage(pageNumber)}
    >
      {props.entry.title}
    </button>
  )
}
