package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.ent.schema.AssetChunk
import org.springframework.ai.embedding.EmbeddingModel
import org.springframework.ai.openai.OpenAiEmbeddingModel
import org.springframework.ai.openai.OpenAiEmbeddingOptions
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
open class EmbeddingConfiguration(
  @Value("\${library.openai.api-key:}") private val openAiApiKey: String,
) {
  companion object {
    const val MODEL = "text-embedding-3-large"
  }

  @Bean
  open fun embeddingModel(): EmbeddingModel {
    val options = OpenAiEmbeddingOptions.builder()
      .apiKey(openAiApiKey)
      .model(MODEL)
      .dimensions(AssetChunk.EMBEDDING_DIMENSIONS)
      .build()

    return OpenAiEmbeddingModel.builder()
      .options(options)
      .build()
  }
}
