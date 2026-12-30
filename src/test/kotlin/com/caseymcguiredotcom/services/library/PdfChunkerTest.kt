package com.caseymcguiredotcom.services.library

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PdfChunkerTest {
  private val pdfChunker = PdfChunker()

  @Test
  fun `a short page becomes one chunk`() {
    val chunks = pdfChunker.splitIntoChunks(listOf(PdfPage(pageNumber = 1, text = "A short page.")))

    assertThat(chunks).containsExactly(TextChunk(position = 0, pageNumber = 1, content = "A short page."))
  }

  @Test
  fun `line breaks and repeated spaces become single spaces`() {
    val chunks = pdfChunker.splitIntoChunks(listOf(PdfPage(pageNumber = 1, text = "  One\ntwo   three\n")))

    assertThat(chunks.single().content).isEqualTo("One two three")
  }

  @Test
  fun `a page of exactly one chunk's words is not split`() {
    val page = PdfPage(pageNumber = 1, text = numberedWords(PdfChunker.WORDS_PER_CHUNK))

    val chunks = pdfChunker.splitIntoChunks(listOf(page))

    assertThat(chunks).hasSize(1)
  }

  @Test
  fun `a long page is split into chunks that each repeat the end of the one before`() {
    val page = PdfPage(pageNumber = 1, text = numberedWords(400))

    val chunks = pdfChunker.splitIntoChunks(listOf(page))

    assertThat(chunks.map { it.position }).containsExactly(0, 1, 2)
    assertThat(firstAndLastWords(chunks[0])).isEqualTo("word0" to "word179")
    assertThat(firstAndLastWords(chunks[1])).isEqualTo("word150" to "word329")
    assertThat(firstAndLastWords(chunks[2])).isEqualTo("word300" to "word399")
  }

  @Test
  fun `chunks do not span pages, and positions carry on from one page to the next`() {
    val pages = listOf(
      PdfPage(pageNumber = 1, text = numberedWords(200)),
      PdfPage(pageNumber = 2, text = "The second page."),
    )

    val chunks = pdfChunker.splitIntoChunks(pages)

    assertThat(chunks.map { it.position }).containsExactly(0, 1, 2)
    assertThat(chunks.map { it.pageNumber }).containsExactly(1, 1, 2)
    assertThat(chunks[2].content).isEqualTo("The second page.")
  }

  @Test
  fun `a blank page produces no chunk`() {
    val pages = listOf(
      PdfPage(pageNumber = 1, text = "First"),
      PdfPage(pageNumber = 2, text = " \n "),
      PdfPage(pageNumber = 3, text = "Third"),
    )

    val chunks = pdfChunker.splitIntoChunks(pages)

    assertThat(chunks.map { it.pageNumber }).containsExactly(1, 3)
    assertThat(chunks.map { it.position }).containsExactly(0, 1)
  }

  @Test
  fun `pages with no text at all produce no chunks`() {
    val chunks = pdfChunker.splitIntoChunks(listOf(PdfPage(pageNumber = 1, text = "")))

    assertThat(chunks).isEmpty()
  }

  private fun numberedWords(count: Int): String {
    return (0 until count).joinToString(" ") { "word$it" }
  }

  private fun firstAndLastWords(chunk: TextChunk): Pair<String, String> {
    val words = chunk.content.split(" ")

    return words.first() to words.last()
  }
}
