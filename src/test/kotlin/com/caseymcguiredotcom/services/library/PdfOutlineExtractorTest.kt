package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.TestPdfs
import com.caseymcguiredotcom.TestPdfs.PdfBookmark
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class PdfOutlineExtractorTest {
  private val pdfOutlineExtractor = PdfOutlineExtractor()

  @TempDir
  lateinit var directory: Path

  @Test
  fun `extracts each outline entry in reading order with the page it starts on`() {
    val pdfFile = directory.resolve("two-chapters.pdf")
    TestPdfs.writePdf(
      pdfFile,
      textOfEachPage = listOf("Cover", "One", "More of one", "Two"),
      outline = listOf(PdfBookmark("Chapter 1", page = 2), PdfBookmark("Chapter 2", page = 4)),
    )

    val outline = pdfOutlineExtractor.extractOutline(pdfFile)

    assertThat(outline).containsExactly(
      TableOfContentsEntry(title = "Chapter 1", pageNumber = 2, children = emptyList()),
      TableOfContentsEntry(title = "Chapter 2", pageNumber = 4, children = emptyList()),
    )
  }

  @Test
  fun `a nested entry is a child of the entry it is under`() {
    val pdfFile = directory.resolve("nested.pdf")
    TestPdfs.writePdf(
      pdfFile,
      textOfEachPage = listOf("One", "One point one", "Two"),
      outline = listOf(
        PdfBookmark("Chapter 1", page = 1, children = listOf(PdfBookmark("Section 1.1", page = 2))),
        PdfBookmark("Chapter 2", page = 3),
      ),
    )

    val outline = pdfOutlineExtractor.extractOutline(pdfFile)

    assertThat(outline).containsExactly(
      TableOfContentsEntry(
        title = "Chapter 1",
        pageNumber = 1,
        children = listOf(TableOfContentsEntry(title = "Section 1.1", pageNumber = 2, children = emptyList())),
      ),
      TableOfContentsEntry(title = "Chapter 2", pageNumber = 3, children = emptyList()),
    )
  }

  @Test
  fun `an entry that points at no page has no page number`() {
    val pdfFile = directory.resolve("entry-without-page.pdf")
    TestPdfs.writePdf(
      pdfFile,
      textOfEachPage = listOf("One"),
      outline = listOf(PdfBookmark("Nowhere", page = null)),
    )

    val outline = pdfOutlineExtractor.extractOutline(pdfFile)

    assertThat(outline).containsExactly(TableOfContentsEntry(title = "Nowhere", pageNumber = null, children = emptyList()))
  }

  @Test
  fun `a bookmark with no title is left out and its children take its place`() {
    val pdfFile = directory.resolve("untitled-bookmark.pdf")
    TestPdfs.writePdf(
      pdfFile,
      textOfEachPage = listOf("One", "Two", "Three"),
      outline = listOf(
        PdfBookmark("Chapter 1", page = 1),
        PdfBookmark("  ", page = 2, children = listOf(PdfBookmark("Chapter 2", page = 2))),
        PdfBookmark("Chapter 3", page = 3),
      ),
    )

    val outline = pdfOutlineExtractor.extractOutline(pdfFile)

    assertThat(outline.map { it.title }).containsExactly("Chapter 1", "Chapter 2", "Chapter 3")
  }

  @Test
  fun `a PDF with no outline has no entries`() {
    val pdfFile = directory.resolve("no-outline.pdf")
    TestPdfs.writePdf(pdfFile, textOfEachPage = listOf("One", "Two"))

    assertThat(pdfOutlineExtractor.extractOutline(pdfFile)).isEmpty()
  }
}
