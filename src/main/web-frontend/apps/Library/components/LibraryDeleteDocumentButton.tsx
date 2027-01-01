import * as React from "react";
import * as stylex from "@stylexjs/stylex";

const styles = stylex.create({
  button: {
    fontFamily: 'inherit',
    fontSize: 14,
    color: '#B91C1C',
    backgroundColor: 'transparent',
    borderWidth: 0,
    padding: 0,
    cursor: 'pointer',
    ':disabled': {
      cursor: 'wait',
      opacity: 0.5,
    },
  },
});

type Props = {
  displayName: string,
  isDeleting: boolean,
  onDelete: () => void,
}

export default function LibraryDeleteDocumentButton(props: Props) {
  function confirmThenDelete() {
    const isConfirmed = window.confirm(`Delete ${props.displayName}? This cannot be undone.`)

    if (isConfirmed) {
      props.onDelete()
    }
  }

  return (
    <button sx={styles.button} disabled={props.isDeleting} onClick={confirmThenDelete}>
      Delete
    </button>
  )
}
