package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.FakeEmbeddingModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class EmbeddingServiceTest {
  private val embeddingModel = FakeEmbeddingModel()

  private val embeddingService = EmbeddingService(embeddingModel)

  @Test
  fun `returns one embedding per text, in the order given`() {
    val embeddings = embeddingService.fetchEmbeddings(listOf("first", "second"))

    assertThat(embeddings).containsExactly(
      embeddingModel.embeddingOf("first"),
      embeddingModel.embeddingOf("second"),
    )
  }

  @Test
  fun `sends the texts in batches`() {
    val texts = (1..250).map { "text $it" }

    val embeddings = embeddingService.fetchEmbeddings(texts)

    assertThat(embeddingModel.requestedBatches.map { it.size }).containsExactly(100, 100, 50)
    assertThat(embeddingModel.requestedBatches.flatten()).isEqualTo(texts)
    assertThat(embeddings).hasSize(250)
    assertThat(embeddings.last()).isEqualTo(embeddingModel.embeddingOf("text 250"))
  }

  @Test
  fun `sends nothing when there are no texts`() {
    val embeddings = embeddingService.fetchEmbeddings(emptyList())

    assertThat(embeddings).isEmpty()
    assertThat(embeddingModel.requestedBatches).isEmpty()
  }
}
