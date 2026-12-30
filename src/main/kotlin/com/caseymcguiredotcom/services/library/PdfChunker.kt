package com.caseymcguiredotcom.services.library

import org.springframework.stereotype.Component

@Component
class PdfChunker {
  companion object {
    const val WORDS_PER_CHUNK = 180
    const val WORDS_REPEATED_FROM_PREVIOUS_CHUNK = 30
    private val WHITESPACE = Regex("\\s+")
  }

  fun splitIntoChunks(pages: List<PdfPage>): List<TextChunk> {
    val chunks = mutableListOf<TextChunk>()

    for (page in pages) {
      for (passage in splitIntoOverlappingPassages(page.text)) {
        chunks += TextChunk(position = chunks.size, pageNumber = page.pageNumber, content = passage)
      }
    }

    return chunks
  }

  private fun splitIntoOverlappingPassages(text: String): List<String> {
    val words = text.split(WHITESPACE).filter { it.isNotBlank() }
    val passages = mutableListOf<String>()
    var start = 0

    while (start < words.size) {
      val end = minOf(start + WORDS_PER_CHUNK, words.size)
      passages += words.subList(start, end).joinToString(" ")

      val reachedLastWord = end == words.size
      if (reachedLastWord) {
        break
      }

      start += WORDS_PER_CHUNK - WORDS_REPEATED_FROM_PREVIOUS_CHUNK
    }

    return passages
  }
}
