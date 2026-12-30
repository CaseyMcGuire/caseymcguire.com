package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.TestPdfs
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

class PdfTextExtractorTest {
  private val pdfTextExtractor = PdfTextExtractor()

  @TempDir
  lateinit var directory: Path

  @Test
  fun `extracts the text of each page with its page number`() {
    val pdfFile = directory.resolve("two-pages.pdf")
    TestPdfs.writePdf(pdfFile, listOf("The first page", "The second page"))

    val pages = pdfTextExtractor.extractPages(pdfFile)

    assertThat(pages.map { it.pageNumber }).containsExactly(1, 2)
    assertThat(pages.map { it.text.trim() }).containsExactly("The first page", "The second page")
  }

  @Test
  fun `a page with no text comes back blank`() {
    val pdfFile = directory.resolve("blank-middle-page.pdf")
    TestPdfs.writePdf(pdfFile, listOf("Before", "", "After"))

    val pages = pdfTextExtractor.extractPages(pdfFile)

    assertThat(pages.map { it.pageNumber }).containsExactly(1, 2, 3)
    assertThat(pages[1].text).isBlank()
  }

  @Test
  fun `a file that is not a PDF cannot be read`() {
    val textFile = directory.resolve("notes.pdf")
    Files.writeString(textFile, "These are only notes.")

    assertThatThrownBy { pdfTextExtractor.extractPages(textFile) }
      .isInstanceOf(IOException::class.java)
  }
}
