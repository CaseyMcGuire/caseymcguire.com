import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import PdfTableOfContentsList from "apps/Library/components/pdf/PdfTableOfContentsList";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";

const styles = stylex.create({
  panel: {
    flexShrink: 0,
    width: 280,
    overflowY: 'auto',
    paddingVertical: 8,
    borderRightWidth: 1,
    borderRightStyle: 'solid',
    borderRightColor: '#E5E5E5',
    fontSize: 14,
    boxSizing: 'border-box',
  },
});

type Props = {
  entries: TableOfContentsEntry[],
  onJumpToPage: (pageNumber: number) => void,
}

export default function PdfTableOfContentsPanel(props: Props) {
  return (
    <nav sx={styles.panel}>
      <PdfTableOfContentsList entries={props.entries} level={0} onJumpToPage={props.onJumpToPage} />
    </nav>
  )
}
