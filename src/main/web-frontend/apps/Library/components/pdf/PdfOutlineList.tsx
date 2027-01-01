import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import PdfOutlineEntryRow from "apps/Library/components/pdf/PdfOutlineEntryRow";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";

const styles = stylex.create({
  list: {
    margin: 0,
    padding: 0,
    listStyleType: 'none',
  },
});

type Props = {
  entries: TableOfContentsEntry[],
  level: number,
  onJumpToPage: (pageNumber: number) => void,
}

export default function PdfOutlineList(props: Props) {
  return (
    <ul sx={styles.list}>
      {props.entries.map((entry, index) => (
        <li key={index}>
          <PdfOutlineEntryRow entry={entry} level={props.level} onJumpToPage={props.onJumpToPage} />

          {entry.children.length > 0 && (
            <PdfOutlineList entries={entry.children} level={props.level + 1} onJumpToPage={props.onJumpToPage} />
          )}
        </li>
      ))}
    </ul>
  )
}
