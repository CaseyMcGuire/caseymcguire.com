import * as React from "react";
import type {PDFDocumentProxy} from "pdfjs-dist";

const ZOOM_STEP = 0.25
const MIN_ZOOM = 0.5
const MAX_ZOOM = 3

export type LoadedPdf = {
  pageCount: number,
  pageHeightPerWidth: number,
}

// One entry of the outline a PDF carries, such as a chapter. pageNumber is null when the entry
// does not point at a page of the file.
export type PdfOutlineEntry = {
  title: string,
  pageNumber: number | null,
  children: PdfOutlineEntry[],
}

type PdfJsOutlineNode = Awaited<ReturnType<PDFDocumentProxy['getOutline']>>[number]

// The state behind the PDF viewer: the loaded file's page count, page shape and outline, the zoom
// level, the page being read and whether the outline is shown, with the actions that change them. Every page is assumed to have
// the first page's shape, so that space can be reserved for pages that are not rendered yet.
export function usePdfViewer() {
  const scrollRootRef = React.useRef<HTMLDivElement>(null)
  const [loadedPdf, setLoadedPdf] = React.useState<LoadedPdf | null>(null)
  const [zoom, setZoom] = React.useState(1)
  const [currentPage, setCurrentPage] = React.useState(1)
  const [outline, setOutline] = React.useState<PdfOutlineEntry[]>([])
  const [isOutlineOpen, setIsOutlineOpen] = React.useState(false)

  const recordLoadedPdf = React.useCallback(async (pdf: PDFDocumentProxy) => {
    const firstPage = await pdf.getPage(1)
    const firstPageSize = firstPage.getViewport({scale: 1})

    setLoadedPdf({
      pageCount: pdf.numPages,
      pageHeightPerWidth: firstPageSize.height / firstPageSize.width,
    })

    setOutline(await readOutline(pdf))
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

  const toggleOutline = React.useCallback(() => {
    setIsOutlineOpen(current => !current)
  }, [])

  return {
    scrollRootRef,
    loadedPdf,
    zoom,
    currentPage,
    outline,
    isOutlineOpen,
    canZoomIn: zoom < MAX_ZOOM,
    canZoomOut: zoom > MIN_ZOOM,
    recordLoadedPdf,
    scrollToPage,
    markPageAsCurrent: setCurrentPage,
    zoomIn,
    zoomOut,
    toggleOutline,
  }
}

async function readOutline(pdf: PDFDocumentProxy): Promise<PdfOutlineEntry[]> {
  const nodes = await pdf.getOutline()

  return readOutlineEntries(pdf, nodes ?? [])
}

function readOutlineEntries(pdf: PDFDocumentProxy, nodes: PdfJsOutlineNode[]): Promise<PdfOutlineEntry[]> {
  return Promise.all(nodes.map(async node => ({
    title: node.title,
    pageNumber: await findPageNumber(pdf, node.dest),
    children: await readOutlineEntries(pdf, node.items),
  })))
}

// An outline entry names its target either directly or by a name the file defines elsewhere. The
// target's first part is the page: a reference to it, or in some files its index.
async function findPageNumber(pdf: PDFDocumentProxy, dest: PdfJsOutlineNode['dest']): Promise<number | null> {
  const target = typeof dest === 'string' ? await pdf.getDestination(dest) : dest
  if (target == null) {
    return null
  }

  const page = target[0]
  if (typeof page === 'number') {
    return page + 1
  }

  try {
    return await pdf.getPageIndex(page) + 1
  } catch {
    return null
  }
}
