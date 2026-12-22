package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelInput
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Input
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Input
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Input
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Input
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraInput
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraReasoningEffort
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonInput
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonInput
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumInput
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolInput
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolReasoningEffort
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.services.aichat.AiChatModelChoice
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class AiChatModelChoiceFromInputTest {

  @Test
  fun `a GPT 6_2 Sol input carries its reasoning effort`() {
    val input = AiChatModelInput(
      gpt6_2Sol = Gpt6_2SolInput(reasoningEffort = Gpt6_2SolReasoningEffort.LOW),
    )

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GPT_6_2_SOL, effort = "low"))
  }

  @Test
  fun `a Claude Fable 5_2 input carries its effort`() {
    val input = AiChatModelInput(claudeFable5_2 = ClaudeFable5_2Input(effort = ClaudeFable5_2Effort.XHIGH))

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.CLAUDE_FABLE_5_2, effort = "xhigh"))
  }

  @Test
  fun `a Claude Opus 5_6 input carries its effort`() {
    val input = AiChatModelInput(claudeOpus5_6 = ClaudeOpus5_6Input(effort = ClaudeOpus5_6Effort.XHIGH))

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.CLAUDE_OPUS_5_6, effort = "xhigh"))
  }

  @Test
  fun `a Claude Sonnet 5_6 input carries its effort`() {
    val input = AiChatModelInput(claudeSonnet5_6 = ClaudeSonnet5_6Input(effort = ClaudeSonnet5_6Effort.XHIGH))

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.CLAUDE_SONNET_5_6, effort = "xhigh"))
  }

  @Test
  fun `a Claude Haiku 5_5 input carries its effort`() {
    val input = AiChatModelInput(claudeHaiku5_5 = ClaudeHaiku5_5Input(effort = ClaudeHaiku5_5Effort.XHIGH))

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.CLAUDE_HAIKU_5_5, effort = "xhigh"))
  }

  @Test
  fun `a GPT 6_3 Astra input carries its reasoning effort`() {
    val input = AiChatModelInput(
      gpt6_3Astra = Gpt6_3AstraInput(reasoningEffort = Gpt6_3AstraReasoningEffort.XHIGH),
    )

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GPT_6_3_ASTRA, effort = "xhigh"))
  }

  @Test
  fun `a Gemini 4 Carbon input carries its thinking level`() {
    val input = AiChatModelInput(
      gemini4Carbon = Gemini4CarbonInput(thinkingLevel = Gemini4CarbonThinkingLevel.LOW),
    )

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GEMINI_4_CARBON, effort = "low"))
  }

  @Test
  fun `a Gemini 4 Neon input carries its thinking level`() {
    val input = AiChatModelInput(
      gemini4Neon = Gemini4NeonInput(thinkingLevel = Gemini4NeonThinkingLevel.HIGH),
    )

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GEMINI_4_NEON, effort = "high"))
  }

  @Test
  fun `a Gemini Helium input carries its thinking level`() {
    val input = AiChatModelInput(
      geminiHelium = GeminiHeliumInput(thinkingLevel = GeminiHeliumThinkingLevel.MINIMAL),
    )

    val choice = toAiChatModelChoice(input)

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GEMINI_HELIUM, effort = "minimal"))
  }

  @Test
  fun `a model with no effort set uses that model's default`() {
    val choice = toAiChatModelChoice(AiChatModelInput(gemini4Carbon = Gemini4CarbonInput()))

    assertThat(choice).isEqualTo(AiChatModelChoice(AiChatModel.GEMINI_4_CARBON, effort = null))
  }

  @Test
  fun `an input that names no model is an error`() {
    assertThatThrownBy { toAiChatModelChoice(AiChatModelInput()) }
      .isInstanceOf(IllegalStateException::class.java)
  }
}
