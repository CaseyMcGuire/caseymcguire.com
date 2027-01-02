import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {TableOfContents, ZoomIn, ZoomOut} from "lucide-react";
import IconButton from "components/buttons/IconButton";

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
  },
  endActions: {
    position: 'absolute',
    right: 12,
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
  endActions?: React.ReactNode,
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
        <div sx={styles.tableOfContentsButton}>
          <IconButton icon={TableOfContents} label="Contents" onClick={props.onToggleTableOfContents} />
        </div>
      )}

      <form sx={styles.group} onSubmit={jumpToEnteredPage}>
        <label htmlFor="pdf-page">Page</label>
        <input
          key={props.currentPage}
          id="pdf-page"
          name="page"
          type="text"
          inputMode="numeric"
          defaultValue={props.currentPage}
          sx={styles.pageInput}
        />
        <span>of {props.pageCount}</span>
      </form>

      <div sx={styles.group}>
        <IconButton icon={ZoomOut} label="Zoom out" isDisabled={!props.canZoomOut} onClick={props.onZoomOut} />

        <span>{Math.round(props.zoom * 100)}%</span>

        <IconButton icon={ZoomIn} label="Zoom in" isDisabled={!props.canZoomIn} onClick={props.onZoomIn} />
      </div>

      {props.endActions != null && <div sx={styles.endActions}>{props.endActions}</div>}
    </div>
  )
}
