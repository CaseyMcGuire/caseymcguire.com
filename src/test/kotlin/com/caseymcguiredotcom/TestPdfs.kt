package com.caseymcguiredotcom

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path

object TestPdfs {
  fun writePdf(file: Path, textOfEachPage: List<String>) {
    Files.write(file, buildPdf(textOfEachPage))
  }

  fun buildPdf(textOfEachPage: List<String>): ByteArray {
    val output = ByteArrayOutputStream()

    PDDocument().use { document ->
      for (text in textOfEachPage) {
        val page = PDPage()
        document.addPage(page)

        if (text.isNotEmpty()) {
          writeText(document, page, text)
        }
      }

      document.save(output)
    }

    return output.toByteArray()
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
