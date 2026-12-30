package com.caseymcguiredotcom.services.library

import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.springframework.stereotype.Component
import java.nio.file.Path

@Component
class PdfTextExtractor {
  fun extractPages(pdfFile: Path): List<PdfPage> {
    return Loader.loadPDF(pdfFile.toFile()).use { document ->
      val textStripper = PDFTextStripper()

      (1..document.numberOfPages).map { pageNumber ->
        textStripper.startPage = pageNumber
        textStripper.endPage = pageNumber

        PdfPage(pageNumber = pageNumber, text = textStripper.getText(document))
      }
    }
  }
}
