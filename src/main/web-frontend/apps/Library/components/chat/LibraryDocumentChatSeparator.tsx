import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {Separator} from "react-resizable-panels";

const styles = stylex.create({
  separator: {
    position: 'relative',
    width: 7,
    borderLeftWidth: 1,
    borderLeftStyle: 'solid',
    borderLeftColor: '#E5E5E5',
    backgroundColor: {
      default: '#FAFAFA',
      ':hover': '#BFDBFE',
      ':active': '#93C5FD',
    },
    outlineStyle: 'none',
  },
  grip: {
    position: 'absolute',
    top: '50%',
    left: '50%',
    width: 3,
    height: 36,
    borderRadius: 2,
    backgroundColor: '#A3A3A3',
    transform: 'translate(-50%, -50%)',
  },
});

export default function LibraryDocumentChatSeparator() {
  return (
    <Separator aria-label="Resize chat" {...stylex.props(styles.separator)}>
      <div sx={styles.grip} />
    </Separator>
  )
}
