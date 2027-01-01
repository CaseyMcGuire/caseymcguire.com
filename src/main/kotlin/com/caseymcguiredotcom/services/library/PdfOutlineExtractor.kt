package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.springframework.stereotype.Component
import java.nio.file.Path

/**
 * Reads a PDF's outline, the tree of bookmarks a PDF reader shows beside the pages, as table of
 * contents entries. A PDF need not have one.
 */
@Component
class PdfOutlineExtractor {
  fun extractOutline(pdfFile: Path): List<TableOfContentsEntry> {
    return Loader.loadPDF(pdfFile.toFile()).use { document ->
      val outline = document.documentCatalog.documentOutline
        ?: return@use emptyList()

      outline.children().map { toOutlineEntry(document, it) }
    }
  }

  private fun toOutlineEntry(document: PDDocument, item: PDOutlineItem): TableOfContentsEntry {
    return TableOfContentsEntry(
      title = item.title.orEmpty(),
      pageNumber = findPageNumber(document, item),
      children = item.children().map { toOutlineEntry(document, it) },
    )
  }

  private fun findPageNumber(document: PDDocument, item: PDOutlineItem): Int? {
    val page = item.findDestinationPage(document)
      ?: return null

    val pageIndex = document.pages.indexOf(page)
    val isPageOfThisDocument = pageIndex >= 0

    return if (isPageOfThisDocument) pageIndex + 1 else null
  }
}
