import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import LibraryGenerateTableOfContentsButton from "apps/Library/components/LibraryGenerateTableOfContentsButton";
import LibraryTableOfContentsEditorRow from "apps/Library/components/LibraryTableOfContentsEditorRow";
import {TableOfContentsEditing} from "apps/Library/components/useTableOfContentsEditing";
import {TableOfContentsGeneration} from "apps/Library/components/useTableOfContentsGeneration";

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
  actions: {
    display: 'flex',
    alignItems: 'center',
    gap: 8,
  },
  addButton: {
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
  generation: TableOfContentsGeneration,
}

export default function LibraryTableOfContentsEditor(props: Props) {
  const {editing, generation} = props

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

      {generation.error != null && <div sx={styles.error}>{generation.error}</div>}

      <div sx={styles.actions}>
        <button sx={styles.addButton} type="button" onClick={editing.addEntryAtEnd}>
          Add entry
        </button>

        <LibraryGenerateTableOfContentsButton generation={generation} />
      </div>
    </div>
  )
}
