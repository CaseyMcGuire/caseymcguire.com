package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolReasoningEffort
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraReasoningEffort
import com.caseymcguiredotcom.ent.schema.AiChatModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AiChatModelEffortsTest {

  @Test
  fun `each model's effort enum in the API offers exactly the efforts that model accepts`() {
    val effortsOfferedByApi = mapOf(
      AiChatModel.CLAUDE_FABLE_5_2 to ClaudeFable5_2Effort.entries,
      AiChatModel.CLAUDE_OPUS_5_6 to ClaudeOpus5_6Effort.entries,
      AiChatModel.CLAUDE_SONNET_5_6 to ClaudeSonnet5_6Effort.entries,
      AiChatModel.CLAUDE_HAIKU_5_5 to ClaudeHaiku5_5Effort.entries,
      AiChatModel.GPT_6_2_SOL to Gpt6_2SolReasoningEffort.entries,
      AiChatModel.GPT_6_3_ASTRA to Gpt6_3AstraReasoningEffort.entries,
      AiChatModel.GEMINI_4_CARBON to Gemini4CarbonThinkingLevel.entries,
      AiChatModel.GEMINI_4_NEON to Gemini4NeonThinkingLevel.entries,
      AiChatModel.GEMINI_HELIUM to GeminiHeliumThinkingLevel.entries,
    )

    assertThat(effortsOfferedByApi.keys).containsExactlyInAnyOrderElementsOf(AiChatModel.entries)

    for (model in AiChatModel.entries) {
      val offered = effortsOfferedByApi.getValue(model).map { it.name.lowercase() }

      assertThat(offered).containsExactlyInAnyOrderElementsOf(model.acceptedEfforts)
    }
  }

  @Test
  fun `each model's default effort is one that model accepts`() {
    for (model in AiChatModel.entries) {
      assertThat(model.acceptedEfforts).contains(model.defaultEffort)
    }
  }
}
