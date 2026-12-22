package com.caseymcguiredotcom.ent.schema

enum class AiChatModel(
  val provider: AiChatProvider,
  val providerModelId: String,
) {
  CLAUDE_FABLE_5_2(AiChatProvider.CLAUDE, "claude-fable-5-2"),
  CLAUDE_OPUS_5_6(AiChatProvider.CLAUDE, "claude-opus-5-6"),
  CLAUDE_SONNET_5_6(AiChatProvider.CLAUDE, "claude-sonnet-5-6"),
  CLAUDE_HAIKU_5_5(AiChatProvider.CLAUDE, "claude-haiku-5-5"),
  GPT_6_2_SOL(AiChatProvider.CHATGPT, "gpt-6.2-sol"),
  GPT_6_3_ASTRA(AiChatProvider.CHATGPT, "gpt-6.3-astra"),
  GEMINI_4_CARBON(AiChatProvider.GEMINI, "gemini-4-carbon"),
  GEMINI_4_NEON(AiChatProvider.GEMINI, "gemini-4-neon"),
  GEMINI_HELIUM(AiChatProvider.GEMINI, "gemini-helium"),
}
