import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {TableOfContents} from "lucide-react";

const styles = stylex.create({
  toolbar: {
    position: 'relative',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 24,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#E5E5E5',
    fontSize: 14,
  },
  tableOfContentsButton: {
    position: 'absolute',
    left: 12,
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 4,
    borderWidth: 0,
    borderRadius: 4,
    backgroundColor: {
      default: 'transparent',
      ':hover': '#F0F0F0',
    },
    color: '#404040',
    cursor: 'pointer',
  },
  group: {
    display: 'flex',
    alignItems: 'center',
    gap: 8,
  },
  pageInput: {
    width: 56,
    textAlign: 'right',
  },
});

type Props = {
  currentPage: number,
  pageCount: number,
  zoom: number,
  canZoomIn: boolean,
  canZoomOut: boolean,
  hasTableOfContents: boolean,
  onToggleTableOfContents: () => void,
  onJumpToPage: (pageNumber: number) => void,
  onZoomIn: () => void,
  onZoomOut: () => void,
}

export default function PdfToolbar(props: Props) {
  function jumpToEnteredPage(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault()

    const enteredPage = Number(new FormData(event.currentTarget).get("page"))
    const isPageOfThisPdf = Number.isInteger(enteredPage) && enteredPage >= 1 && enteredPage <= props.pageCount

    if (isPageOfThisPdf) {
      props.onJumpToPage(enteredPage)
    }
  }

  return (
    <div sx={styles.toolbar}>
      {props.hasTableOfContents && (
        <button type="button" title="Contents" sx={styles.tableOfContentsButton} onClick={props.onToggleTableOfContents}>
          <TableOfContents size={20} />
        </button>
      )}

      <form sx={styles.group} onSubmit={jumpToEnteredPage}>
        <label htmlFor="pdf-page">Page</label>
        <input
          key={props.currentPage}
          id="pdf-page"
          name="page"
          type="number"
          min={1}
          max={props.pageCount}
          defaultValue={props.currentPage}
          sx={styles.pageInput}
        />
        <span>of {props.pageCount}</span>
      </form>

      <div sx={styles.group}>
        <button type="button" onClick={props.onZoomOut} disabled={!props.canZoomOut}>−</button>
        <span>{Math.round(props.zoom * 100)}%</span>
        <button type="button" onClick={props.onZoomIn} disabled={!props.canZoomIn}>+</button>
      </div>
    </div>
  )
}
