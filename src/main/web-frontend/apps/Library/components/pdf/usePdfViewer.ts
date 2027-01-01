import * as React from "react";
import type {PDFDocumentProxy} from "pdfjs-dist";

const ZOOM_STEP = 0.25
const MIN_ZOOM = 0.5
const MAX_ZOOM = 3
const MAX_PAGE_WIDTH_AT_FULL_ZOOM = 800
const MARGIN_BESIDE_PAGE = 8
const NARROW_SCREEN = '(max-width: 600px)'

export type LoadedPdf = {
  pageCount: number,
  pageHeightPerWidth: number,
}

/**
 * The state behind the PDF viewer: the loaded file's page count and page shape, the zoom level, the
 * page being read and whether the table of contents is shown, with the actions that change them.
 * Every page is assumed to have the first page's shape, so that space can be reserved for pages
 * that are not rendered yet.
 *
 * At full zoom a page is as wide as the space the viewer has, up to a fixed most, so that a whole
 * page fits across a phone's screen. On a narrow screen the table of contents covers the pages,
 * so choosing an entry there also closes it.
 */
export function usePdfViewer() {
  const scrollRootRef = React.useRef<HTMLDivElement>(null)
  const [loadedPdf, setLoadedPdf] = React.useState<LoadedPdf | null>(null)
  const [zoom, setZoom] = React.useState(1)
  const [currentPage, setCurrentPage] = React.useState(1)
  const [availableWidth, setAvailableWidth] = React.useState<number | null>(null)
  const [isTableOfContentsOpen, setIsTableOfContentsOpen] = React.useState(false)

  const recordLoadedPdf = React.useCallback(async (pdf: PDFDocumentProxy) => {
    const firstPage = await pdf.getPage(1)
    const firstPageSize = firstPage.getViewport({scale: 1})

    setLoadedPdf({
      pageCount: pdf.numPages,
      pageHeightPerWidth: firstPageSize.height / firstPageSize.width,
    })
  }, [])

  // Measures how wide the scrolling area is, and measures again whenever its size changes.
  // Pages are drawn to fit that width.
  React.useEffect(() => {
    const scrollRoot = scrollRootRef.current
    if (scrollRoot == null) {
      return
    }

    const observer = new ResizeObserver(entries => setAvailableWidth(entries[0].contentRect.width))
    observer.observe(scrollRoot)

    return () => observer.disconnect()
  }, [])

  const scrollToPage = React.useCallback((pageNumber: number) => {
    scrollRootRef.current
      ?.querySelector(`[data-page-slot="${pageNumber}"]`)
      ?.scrollIntoView()
  }, [])

  const jumpFromTableOfContents = React.useCallback((pageNumber: number) => {
    scrollToPage(pageNumber)

    // On a narrow screen the table of contents covers the pages, so it is closed to show the page.
    const isScreenNarrow = window.matchMedia(NARROW_SCREEN).matches
    if (isScreenNarrow) {
      setIsTableOfContentsOpen(false)
    }
  }, [scrollToPage])

  const zoomIn = React.useCallback(() => {
    setZoom(current => Math.min(MAX_ZOOM, current + ZOOM_STEP))
  }, [])

  const zoomOut = React.useCallback(() => {
    setZoom(current => Math.max(MIN_ZOOM, current - ZOOM_STEP))
  }, [])

  const toggleTableOfContents = React.useCallback(() => {
    setIsTableOfContentsOpen(current => !current)
  }, [])

  const pageWidthAtFullZoom = availableWidth == null
    ? MAX_PAGE_WIDTH_AT_FULL_ZOOM
    : Math.min(MAX_PAGE_WIDTH_AT_FULL_ZOOM, availableWidth - 2 * MARGIN_BESIDE_PAGE)

  return {
    scrollRootRef,
    pageWidth: Math.round(pageWidthAtFullZoom * zoom),
    loadedPdf,
    zoom,
    currentPage,
    isTableOfContentsOpen,
    canZoomIn: zoom < MAX_ZOOM,
    canZoomOut: zoom > MIN_ZOOM,
    recordLoadedPdf,
    scrollToPage,
    jumpFromTableOfContents,
    markPageAsCurrent: setCurrentPage,
    zoomIn,
    zoomOut,
    toggleTableOfContents,
  }
}
