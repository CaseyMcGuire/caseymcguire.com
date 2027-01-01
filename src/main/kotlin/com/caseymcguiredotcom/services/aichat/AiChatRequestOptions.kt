package com.caseymcguiredotcom.services.aichat

import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.ThinkingConfigAdaptive
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import org.springframework.ai.anthropic.AnthropicChatOptions
import org.springframework.ai.chat.prompt.ChatOptions
import org.springframework.ai.google.genai.GoogleGenAiChatOptions
import org.springframework.ai.google.genai.common.GoogleGenAiThinkingLevel
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions

/**
 * Claude requires a limit on the length of a reply, and Spring AI's default of 4,096 tokens cuts a
 * long answer short. This is near the most a request that is not streamed may ask for.
 */
private const val MAX_TOKENS_IN_CLAUDE_REPLY = 20_000

/**
 * Asks ChatGPT for a summary of its reasoning, at the level of detail it chooses.
 */
private const val CHATGPT_REASONING_SUMMARY = "auto"

fun buildRequestOptions(choice: AiChatModelChoice): ChatOptions.Builder<*> {
  return when (choice.model.provider) {
    AiChatProvider.CLAUDE -> buildClaudeOptions(choice)
    AiChatProvider.CHATGPT -> buildChatGptOptions(choice)
    AiChatProvider.GEMINI -> buildGeminiOptions(choice)
  }
}

private fun buildClaudeOptions(choice: AiChatModelChoice): ChatOptions.Builder<*> {
  val options = AnthropicChatOptions.builder()
    .model(choice.model.providerModelId)
    .maxTokens(MAX_TOKENS_IN_CLAUDE_REPLY)
    .thinkingAdaptive(ThinkingConfigAdaptive.Display.SUMMARIZED)

  if (choice.effort != null) {
    options.effort(OutputConfig.Effort.of(choice.effort))
  }

  return options
}

private fun buildChatGptOptions(choice: AiChatModelChoice): ChatOptions.Builder<*> {
  val options = OpenAiResponsesChatOptions.builder()
    .model(choice.model.providerModelId)
    .reasoningSummary(CHATGPT_REASONING_SUMMARY)

  if (choice.effort != null) {
    options.reasoningEffort(choice.effort)
  }

  return options
}

private fun buildGeminiOptions(choice: AiChatModelChoice): ChatOptions.Builder<*> {
  val options = GoogleGenAiChatOptions.builder()
    .model(choice.model.providerModelId)
    .includeThoughts(true)

  if (choice.effort != null) {
    options.thinkingLevel(GoogleGenAiThinkingLevel.valueOf(choice.effort.uppercase()))
  }

  return options
}
