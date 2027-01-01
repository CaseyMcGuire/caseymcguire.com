package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.springframework.stereotype.Component
import java.nio.file.Path

/**
 * Reads a PDF's outline, the tree of bookmarks a PDF reader shows beside the pages, as table of
 * contents entries. A PDF need not have one. A bookmark with no title is left out, and its children
 * take its place.
 */
@Component
class PdfOutlineExtractor {
  fun extractOutline(pdfFile: Path): List<TableOfContentsEntry> {
    return Loader.loadPDF(pdfFile.toFile()).use { document ->
      val outline = document.documentCatalog.documentOutline
        ?: return@use emptyList()

      toEntries(document, outline.children())
    }
  }

  private fun toEntries(document: PDDocument, items: Iterable<PDOutlineItem>): List<TableOfContentsEntry> {
    return items.flatMap { item ->
      val title = item.title.orEmpty().trim()
      val children = toEntries(document, item.children())

      if (title.isEmpty()) {
        children
      } else {
        listOf(TableOfContentsEntry(title = title, pageNumber = findPageNumber(document, item), children = children))
      }
    }
  }

  private fun findPageNumber(document: PDDocument, item: PDOutlineItem): Int? {
    val page = item.findDestinationPage(document)
      ?: return null

    val pageIndex = document.pages.indexOf(page)
    val isPageOfThisDocument = pageIndex >= 0

    return if (isPageOfThisDocument) pageIndex + 1 else null
  }
}
