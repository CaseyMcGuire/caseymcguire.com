import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {Document, pdfjs} from "react-pdf";
import "react-pdf/dist/Page/AnnotationLayer.css";
import "react-pdf/dist/Page/TextLayer.css";
import PdfTableOfContentsPanel from "apps/Library/components/pdf/PdfTableOfContentsPanel";
import PdfPageSlot from "apps/Library/components/pdf/PdfPageSlot";
import PdfToolbar from "apps/Library/components/pdf/PdfToolbar";
import {usePdfViewer} from "apps/Library/components/pdf/usePdfViewer";
import {TableOfContentsEntry} from "apps/Library/components/tableOfContentsRows";

pdfjs.GlobalWorkerOptions.workerSrc = new URL(
  "pdfjs-dist/build/pdf.worker.min.mjs",
  import.meta.url,
).toString()

const styles = stylex.create({
  viewer: {
    display: 'flex',
    flexDirection: 'column',
    flexGrow: 1,
    minHeight: 0,
  },
  body: {
    position: 'relative',
    display: 'flex',
    flexGrow: 1,
    minHeight: 0,
  },
  scrollArea: {
    flexGrow: 1,
    minWidth: 0,
    overflow: 'auto',
    backgroundColor: '#F0F0F0',
  },
  pages: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: 16,
    paddingVertical: 16,
    width: 'max-content',
    minWidth: '100%',
    boxSizing: 'border-box',
  },
  message: {
    padding: 24,
    fontSize: 14,
    color: '#525252',
  },
});

type Props = {
  url: string,
  tableOfContents: TableOfContentsEntry[],
  toolbarEndActions?: React.ReactNode,
}

export default function PdfViewer(props: Props) {
  const viewer = usePdfViewer()
  const {loadedPdf} = viewer

  const {pageWidth} = viewer
  const hasTableOfContents = props.tableOfContents.length > 0

  return (
    <div sx={styles.viewer}>
      {loadedPdf != null && (
        <PdfToolbar
          currentPage={viewer.currentPage}
          pageCount={loadedPdf.pageCount}
          zoom={viewer.zoom}
          canZoomIn={viewer.canZoomIn}
          canZoomOut={viewer.canZoomOut}
          hasTableOfContents={hasTableOfContents}
          onToggleTableOfContents={viewer.toggleTableOfContents}
          onJumpToPage={viewer.scrollToPage}
          onZoomIn={viewer.zoomIn}
          onZoomOut={viewer.zoomOut}
          endActions={props.toolbarEndActions}
        />
      )}

      <div sx={styles.body}>
        {hasTableOfContents && viewer.isTableOfContentsOpen && (
          <PdfTableOfContentsPanel
            entries={props.tableOfContents}
            onJumpToPage={viewer.jumpFromTableOfContents} />
        )}

        <div ref={viewer.scrollRootRef} sx={styles.scrollArea}>
          <Document
            file={props.url}
            suspense={false}
            loading={<div sx={styles.message}>Loading…</div>}
            error={<div sx={styles.message}>This file could not be shown.</div>}
            externalLinkTarget="_blank"
            externalLinkRel="noopener noreferrer"
            onLoadSuccess={viewer.recordLoadedPdf}
            onItemClick={item => viewer.scrollToPage(item.pageNumber)}
          >
            {loadedPdf != null && (
              <div sx={styles.pages}>
                {Array.from({length: loadedPdf.pageCount}, (_, index) => (
                  <PdfPageSlot
                    key={index}
                    pageNumber={index + 1}
                    width={pageWidth}
                    height={Math.round(pageWidth * loadedPdf.pageHeightPerWidth)}
                    scrollRootRef={viewer.scrollRootRef}
                    onBecomeCurrent={viewer.markPageAsCurrent}
                  />
                ))}
              </div>
            )}
          </Document>
        </div>
      </div>
    </div>
  )
}
