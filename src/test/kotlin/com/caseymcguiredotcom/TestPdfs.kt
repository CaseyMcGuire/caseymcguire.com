package com.caseymcguiredotcom

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path

object TestPdfs {
  fun writePdf(file: Path, textOfEachPage: List<String>, outline: List<PdfBookmark> = emptyList()) {
    Files.write(file, buildPdf(textOfEachPage, outline))
  }

  fun buildPdf(textOfEachPage: List<String>, outline: List<PdfBookmark> = emptyList()): ByteArray {
    val output = ByteArrayOutputStream()

    PDDocument().use { document ->
      for (text in textOfEachPage) {
        val page = PDPage()
        document.addPage(page)

        if (text.isNotEmpty()) {
          writeText(document, page, text)
        }
      }

      if (outline.isNotEmpty()) {
        document.documentCatalog.documentOutline = buildOutline(document, outline)
      }

      document.save(output)
    }

    return output.toByteArray()
  }

  data class PdfBookmark(
    val title: String,
    val page: Int?,
    val children: List<PdfBookmark> = emptyList(),
  )

  private fun buildOutline(document: PDDocument, entries: List<PdfBookmark>): PDDocumentOutline {
    val outline = PDDocumentOutline()

    for (entry in entries) {
      outline.addLast(buildOutlineItem(document, entry))
    }

    return outline
  }

  private fun buildOutlineItem(document: PDDocument, entry: PdfBookmark): PDOutlineItem {
    val item = PDOutlineItem()
    item.title = entry.title

    if (entry.page != null) {
      item.setDestination(document.getPage(entry.page - 1))
    }

    for (child in entry.children) {
      item.addLast(buildOutlineItem(document, child))
    }

    return item
  }

  private fun writeText(document: PDDocument, page: PDPage, text: String) {
    PDPageContentStream(document, page).use { content ->
      content.beginText()
      content.setFont(PDType1Font(Standard14Fonts.FontName.HELVETICA), 12f)
      content.newLineAtOffset(50f, 700f)
      content.showText(text)
      content.endText()
    }
  }
}
