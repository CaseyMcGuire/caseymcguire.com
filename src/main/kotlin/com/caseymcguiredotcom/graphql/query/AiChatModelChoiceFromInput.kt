package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelInput
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.services.aichat.AiChatModelChoice

fun toAiChatModelChoice(input: AiChatModelInput): AiChatModelChoice {
  val claudeFable5_2 = input.claudeFable5_2
  val claudeOpus5_6 = input.claudeOpus5_6
  val claudeSonnet5_6 = input.claudeSonnet5_6
  val claudeHaiku5_5 = input.claudeHaiku5_5
  val gpt6_2Sol = input.gpt6_2Sol
  val gpt6_3Astra = input.gpt6_3Astra
  val gemini4Carbon = input.gemini4Carbon
  val gemini4Neon = input.gemini4Neon
  val geminiHelium = input.geminiHelium

  return when {
    claudeFable5_2 != null -> AiChatModelChoice(
      model = AiChatModel.CLAUDE_FABLE_5_2,
      effort = claudeFable5_2.effort?.name?.lowercase(),
    )
    claudeOpus5_6 != null -> AiChatModelChoice(
      model = AiChatModel.CLAUDE_OPUS_5_6,
      effort = claudeOpus5_6.effort?.name?.lowercase(),
    )
    claudeSonnet5_6 != null -> AiChatModelChoice(
      model = AiChatModel.CLAUDE_SONNET_5_6,
      effort = claudeSonnet5_6.effort?.name?.lowercase(),
    )
    claudeHaiku5_5 != null -> AiChatModelChoice(
      model = AiChatModel.CLAUDE_HAIKU_5_5,
      effort = claudeHaiku5_5.effort?.name?.lowercase(),
    )
    gpt6_3Astra != null -> AiChatModelChoice(
      model = AiChatModel.GPT_6_3_ASTRA,
      effort = gpt6_3Astra.reasoningEffort?.name?.lowercase(),
    )
    gpt6_2Sol != null -> AiChatModelChoice(
      model = AiChatModel.GPT_6_2_SOL,
      effort = gpt6_2Sol.reasoningEffort?.name?.lowercase(),
    )
    gemini4Carbon != null -> AiChatModelChoice(
      model = AiChatModel.GEMINI_4_CARBON,
      effort = gemini4Carbon.thinkingLevel?.name?.lowercase(),
    )
    gemini4Neon != null -> AiChatModelChoice(
      model = AiChatModel.GEMINI_4_NEON,
      effort = gemini4Neon.thinkingLevel?.name?.lowercase(),
    )
    geminiHelium != null -> AiChatModelChoice(
      model = AiChatModel.GEMINI_HELIUM,
      effort = geminiHelium.thinkingLevel?.name?.lowercase(),
    )
    else -> error("AiChatModelInput names no model")
  }
}
