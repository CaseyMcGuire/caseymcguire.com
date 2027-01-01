import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import PdfOutlineList from "apps/Library/components/pdf/PdfOutlineList";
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

export default function PdfOutlinePanel(props: Props) {
  return (
    <nav sx={styles.panel}>
      <PdfOutlineList entries={props.entries} level={0} onJumpToPage={props.onJumpToPage} />
    </nav>
  )
}
