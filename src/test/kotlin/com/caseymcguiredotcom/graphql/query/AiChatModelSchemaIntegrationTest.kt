package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.netflix.graphql.dgs.DgsQueryExecutor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class AiChatModelSchemaIntegrationTest @Autowired constructor(
  private val queryExecutor: DgsQueryExecutor,
) : AbstractIntegrationTest() {

  @Test
  fun `aiChatConfig exposes the configured provider and its model options`() {
    // The test application only has an Anthropic API key.
    val config: Map<String, Any?> = queryExecutor.executeAndExtractJsonPath(
      """
      {
        aiChatConfig {
          defaultModel
          modelGroups {
            provider
            label
            models {
              model
              ... on ClaudeFable5_2Option {
                defaultEffort
              }
            }
          }
        }
      }
      """.trimIndent(),
      "data.aiChatConfig",
    )

    assertThat(config["defaultModel"]).isEqualTo("CLAUDE_FABLE_5_2")
    assertThat(config["modelGroups"]).isEqualTo(
      listOf(
        mapOf(
          "provider" to "CLAUDE",
          "label" to "Anthropic",
          "models" to listOf(
            mapOf("model" to "CLAUDE_FABLE_5_2", "defaultEffort" to "XHIGH"),
            mapOf("model" to "CLAUDE_OPUS_5_6"),
            mapOf("model" to "CLAUDE_SONNET_5_6"),
            mapOf("model" to "CLAUDE_HAIKU_5_5"),
          ),
        ),
      ),
    )
  }

  @Test
  fun `sendMessage refuses a model input that names two models`() {
    val result = queryExecutor.execute(
      """
      subscription {
        sendMessage(message: "Hello", model: { claudeSonnet5_6: {}, gemini4Carbon: {} }) {
          __typename
        }
      }
      """.trimIndent(),
    )

    assertThat(result.errors).isNotEmpty()
    assertThat(result.errors.first().message).contains("AiChatModelInput")
  }

  @Test
  fun `sendMessage refuses an effort the model does not accept`() {
    val result = queryExecutor.execute(
      """
      subscription {
        sendMessage(message: "Hello", model: { gemini4Carbon: { thinkingLevel: MINIMAL } }) {
          __typename
        }
      }
      """.trimIndent(),
    )

    assertThat(result.errors).isNotEmpty()
    assertThat(result.errors.first().message).contains("MINIMAL")
  }

  @Test
  fun `sendMessage refuses a request that names no model`() {
    val result = queryExecutor.execute(
      """
      subscription {
        sendMessage(message: "Hello") {
          __typename
        }
      }
      """.trimIndent(),
    )

    assertThat(result.errors).isNotEmpty()
    assertThat(result.errors.first().message).contains("model")
  }
}
