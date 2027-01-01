import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import LibraryTableOfContentsEditorRow from "apps/Library/components/LibraryTableOfContentsEditorRow";
import {TableOfContentsEditing} from "apps/Library/components/useTableOfContentsEditing";

const styles = stylex.create({
  editor: {
    display: 'flex',
    flexDirection: 'column',
    gap: 8,
  },
  empty: {
    fontSize: 14,
    color: '#525252',
  },
  error: {
    fontSize: 14,
    color: '#B91C1C',
  },
  addButton: {
    alignSelf: 'flex-start',
    fontFamily: 'inherit',
    fontSize: 14,
    paddingVertical: 6,
    paddingHorizontal: 12,
    color: '#525252',
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#D4D4D4',
    borderRadius: 6,
    cursor: 'pointer',
  },
});

type Props = {
  editing: TableOfContentsEditing,
}

export default function LibraryTableOfContentsEditor(props: Props) {
  const {editing} = props

  return (
    <div sx={styles.editor}>
      {editing.rows.length === 0 && <div sx={styles.empty}>This document has no table of contents.</div>}

      {editing.rows.map((row, index) =>
        <LibraryTableOfContentsEditorRow
          key={row.id}
          row={row}
          titleInput={editing.registerTitle(index)}
          pageNumberInput={editing.registerPageNumber(index)}
          onOutdent={() => editing.outdentEntry(index)}
          onIndent={() => editing.indentEntry(index)}
          onAddBelow={() => editing.addEntryBelow(index)}
          onRemove={() => editing.removeEntry(index)}
        />
      )}

      {editing.error != null && <div sx={styles.error}>{editing.error}</div>}

      <button sx={styles.addButton} type="button" onClick={editing.addEntryAtEnd}>
        Add entry
      </button>
    </div>
  )
}
