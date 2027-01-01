package com.caseymcguiredotcom.ent.schema

enum class AiChatModel(
  val provider: AiChatProvider,
  val providerModelId: String,
  val label: String,
  val acceptedEfforts: Set<String>,
  val defaultEffort: String,
) {
  CLAUDE_FABLE_5_2(AiChatProvider.CLAUDE, "claude-fable-5-2", "Claude Fable 5.2", setOf("low", "medium", "high", "xhigh", "max"), "xhigh"),
  CLAUDE_OPUS_5_6(AiChatProvider.CLAUDE, "claude-opus-5-6", "Claude Opus 5.6", setOf("low", "medium", "high", "xhigh", "max"), "xhigh"),
  CLAUDE_SONNET_5_6(AiChatProvider.CLAUDE, "claude-sonnet-5-6", "Claude Sonnet 5.6", setOf("low", "medium", "high", "xhigh", "max"), "xhigh"),
  CLAUDE_HAIKU_5_5(AiChatProvider.CLAUDE, "claude-haiku-5-5", "Claude Haiku 5.5", setOf("low", "medium", "high", "xhigh", "max"), "xhigh"),
  GPT_6_2_SOL(AiChatProvider.CHATGPT, "gpt-6.2-sol", "GPT-6.2 Sol", setOf("low", "medium", "high", "xhigh"), "xhigh"),
  GPT_6_3_ASTRA(AiChatProvider.CHATGPT, "gpt-6.3-astra", "GPT-6.3 Astra", setOf("low", "medium", "high", "xhigh", "max"), "max"),
  GEMINI_4_CARBON(AiChatProvider.GEMINI, "gemini-4-carbon", "Gemini 4 Carbon", setOf("low", "medium", "high"), "high"),
  GEMINI_4_NEON(AiChatProvider.GEMINI, "gemini-4-neon", "Gemini 4 Neon", setOf("low", "medium", "high"), "high"),
  GEMINI_HELIUM(AiChatProvider.GEMINI, "gemini-helium", "Gemini Helium", setOf("minimal", "low", "medium", "high"), "high"),
}
