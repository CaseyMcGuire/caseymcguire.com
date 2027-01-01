import * as React from "react";
import type {PDFDocumentProxy} from "pdfjs-dist";

const ZOOM_STEP = 0.25
const MIN_ZOOM = 0.5
const MAX_ZOOM = 3

export type LoadedPdf = {
  pageCount: number,
  pageHeightPerWidth: number,
}

// The state behind the PDF viewer: the loaded file's page count and page shape, the zoom level, the
// page being read and whether the table of contents is shown, with the actions that change them.
// Every page is assumed to have the first page's shape, so that space can be reserved for pages
// that are not rendered yet.
export function usePdfViewer() {
  const scrollRootRef = React.useRef<HTMLDivElement>(null)
  const [loadedPdf, setLoadedPdf] = React.useState<LoadedPdf | null>(null)
  const [zoom, setZoom] = React.useState(1)
  const [currentPage, setCurrentPage] = React.useState(1)
  const [isTableOfContentsOpen, setIsTableOfContentsOpen] = React.useState(false)

  const recordLoadedPdf = React.useCallback(async (pdf: PDFDocumentProxy) => {
    const firstPage = await pdf.getPage(1)
    const firstPageSize = firstPage.getViewport({scale: 1})

    setLoadedPdf({
      pageCount: pdf.numPages,
      pageHeightPerWidth: firstPageSize.height / firstPageSize.width,
    })
  }, [])

  const scrollToPage = React.useCallback((pageNumber: number) => {
    scrollRootRef.current
      ?.querySelector(`[data-page-slot="${pageNumber}"]`)
      ?.scrollIntoView()
  }, [])

  const zoomIn = React.useCallback(() => {
    setZoom(current => Math.min(MAX_ZOOM, current + ZOOM_STEP))
  }, [])

  const zoomOut = React.useCallback(() => {
    setZoom(current => Math.max(MIN_ZOOM, current - ZOOM_STEP))
  }, [])

  const toggleTableOfContents = React.useCallback(() => {
    setIsTableOfContentsOpen(current => !current)
  }, [])

  return {
    scrollRootRef,
    loadedPdf,
    zoom,
    currentPage,
    isTableOfContentsOpen,
    canZoomIn: zoom < MAX_ZOOM,
    canZoomOut: zoom > MIN_ZOOM,
    recordLoadedPdf,
    scrollToPage,
    markPageAsCurrent: setCurrentPage,
    zoomIn,
    zoomOut,
    toggleTableOfContents,
  }
}
