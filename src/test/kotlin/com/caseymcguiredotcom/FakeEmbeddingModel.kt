package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.schema.AssetChunk
import org.springframework.ai.document.Document
import org.springframework.ai.embedding.Embedding
import org.springframework.ai.embedding.EmbeddingModel
import org.springframework.ai.embedding.EmbeddingRequest
import org.springframework.ai.embedding.EmbeddingResponse
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@Component
@Primary
class FakeEmbeddingModel : EmbeddingModel {
  val requestedBatches = CopyOnWriteArrayList<List<String>>()

  var beforeResponding: () -> Unit = {}

  private val assignedEmbeddings = ConcurrentHashMap<String, FloatArray>()

  fun assignEmbedding(text: String, embedding: FloatArray) {
    assignedEmbeddings[text] = embedding
  }

  fun embeddingOf(text: String): FloatArray {
    val assignedEmbedding = assignedEmbeddings[text]
    if (assignedEmbedding != null) {
      return assignedEmbedding
    }

    val seed = Math.floorMod(text.hashCode(), 1000)

    return FloatArray(AssetChunk.EMBEDDING_DIMENSIONS) { index -> ((seed + index) % 1000) / 1000f }
  }

  override fun call(request: EmbeddingRequest): EmbeddingResponse {
    requestedBatches.add(request.instructions.toList())
    beforeResponding()

    val embeddings = request.instructions.mapIndexed { index, text -> Embedding(embeddingOf(text), index) }

    return EmbeddingResponse(embeddings)
  }

  override fun embed(document: Document): FloatArray {
    return embeddingOf(document.text.orEmpty())
  }
}
