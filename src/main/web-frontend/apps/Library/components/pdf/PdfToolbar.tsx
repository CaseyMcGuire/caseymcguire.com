import * as React from "react";
import * as stylex from "@stylexjs/stylex";

const styles = stylex.create({
  toolbar: {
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
