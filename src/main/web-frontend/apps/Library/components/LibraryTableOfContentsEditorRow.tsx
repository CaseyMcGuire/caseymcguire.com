import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {UseFormRegisterReturn} from "react-hook-form";
import {TableOfContentsEditorRow} from "apps/Library/components/useTableOfContentsEditing";

const styles = stylex.create({
  row: {
    display: 'flex',
    flexDirection: 'column',
    gap: 4,
  },
  indent: (level: number) => ({
    paddingLeft: level * 24,
  }),
  controls: {
    display: 'flex',
    alignItems: 'center',
    gap: 6,
  },
  input: {
    fontFamily: 'inherit',
    fontSize: 14,
    paddingVertical: 6,
    paddingHorizontal: 8,
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#D4D4D4',
    borderRadius: 6,
  },
  titleInput: {
    flexGrow: 1,
    minWidth: 0,
  },
  pageNumberInput: {
    width: 72,
  },
  invalidInput: {
    borderColor: '#B91C1C',
  },
  button: {
    fontFamily: 'inherit',
    fontSize: 14,
    width: 28,
    height: 28,
    padding: 0,
    color: '#525252',
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderStyle: 'solid',
    borderColor: '#D4D4D4',
    borderRadius: 6,
    cursor: 'pointer',
    ':disabled': {
      cursor: 'default',
      opacity: 0.4,
    },
  },
  error: {
    fontSize: 13,
    color: '#B91C1C',
  },
});

type Props = {
  row: TableOfContentsEditorRow,
  titleInput: UseFormRegisterReturn,
  pageNumberInput: UseFormRegisterReturn,
  onOutdent: () => void,
  onIndent: () => void,
  onAddBelow: () => void,
  onRemove: () => void,
}

export default function LibraryTableOfContentsEditorRow(props: Props) {
  const {row} = props
  const removeHint = row.canRemove ? 'Remove' : 'Remove the entries under this one first'

  return (
    <div sx={[styles.row, styles.indent(row.level)]}>
      <div sx={styles.controls}>
        <input
          sx={[styles.input, styles.titleInput, row.titleError != null && styles.invalidInput]}
          placeholder="Title"
          {...props.titleInput}
        />

        <input
          sx={[styles.input, styles.pageNumberInput, row.pageNumberError != null && styles.invalidInput]}
          placeholder="Page"
          inputMode="numeric"
          {...props.pageNumberInput}
        />

        <button
          sx={styles.button}
          type="button"
          title="Outdent"
          aria-label="Outdent"
          disabled={!row.canOutdent}
          onClick={props.onOutdent}
        >
          ←
        </button>

        <button
          sx={styles.button}
          type="button"
          title="Indent"
          aria-label="Indent"
          disabled={!row.canIndent}
          onClick={props.onIndent}
        >
          →
        </button>

        <button
          sx={styles.button}
          type="button"
          title="Add an entry below"
          aria-label="Add an entry below"
          onClick={props.onAddBelow}
        >
          +
        </button>

        <button
          sx={styles.button}
          type="button"
          title={removeHint}
          aria-label={removeHint}
          disabled={!row.canRemove}
          onClick={props.onRemove}
        >
          ×
        </button>
      </div>

      {row.titleError != null && <div sx={styles.error}>{row.titleError}</div>}

      {row.pageNumberError != null && <div sx={styles.error}>{row.pageNumberError}</div>}
    </div>
  )
}
