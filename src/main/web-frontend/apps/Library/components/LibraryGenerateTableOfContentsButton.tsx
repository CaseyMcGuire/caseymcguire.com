import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {TableOfContentsGeneration} from "apps/Library/components/useTableOfContentsGeneration";

const styles = stylex.create({
  button: {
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
    ':disabled': {
      cursor: 'default',
      opacity: 0.5,
    },
  },
});

type Props = {
  generation: TableOfContentsGeneration,
}

export default function LibraryGenerateTableOfContentsButton(props: Props) {
  const {generation} = props

  return (
    <button sx={styles.button} type="button" disabled={generation.isGenerating} onClick={generation.generate}>
      {generation.isGenerating ? 'Generating…' : 'Generate with AI'}
    </button>
  )
}
