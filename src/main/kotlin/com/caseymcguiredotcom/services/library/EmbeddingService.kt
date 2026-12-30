package com.caseymcguiredotcom.services.library

import org.springframework.ai.embedding.EmbeddingModel
import org.springframework.stereotype.Service

@Service
class EmbeddingService(
  private val embeddingModel: EmbeddingModel,
) {
  companion object {
    const val TEXTS_PER_REQUEST = 100
  }

  fun fetchEmbeddings(texts: List<String>): List<FloatArray> {
    return texts
      .chunked(TEXTS_PER_REQUEST)
      .flatMap { batch -> embeddingModel.embed(batch) }
  }
}
