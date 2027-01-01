package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.google.genai.Client
import org.springframework.ai.anthropic.AnthropicChatModel
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.google.genai.GoogleGenAiChatModel
import org.springframework.ai.google.genai.GoogleGenAiChatOptions
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
open class AiChatConfiguration(
  @Value("\${aichat.chatgpt.api-key:}") private val chatGptApiKey: String,
  @Value("\${aichat.gemini.api-key:}") private val geminiApiKey: String,
) {
  companion object {
    /**
     * How long ChatGPT may take over one reply, from the request to the last piece of a streamed
     * answer. Spring AI's default of 60 seconds cuts off a long answer while it is still arriving.
     */
    private val CHATGPT_REPLY_TIMEOUT: Duration = Duration.ofMinutes(10)
  }


  @Bean
  fun aiChatClients(anthropicChatModel: AnthropicChatModel): AiChatClients {
    val chatModels = mutableMapOf<AiChatProvider, ChatModel>()
    chatModels[AiChatProvider.CLAUDE] = anthropicChatModel

    if (chatGptApiKey.isNotBlank()) {
      chatModels[AiChatProvider.CHATGPT] = buildChatGptModel()
    }

    if (geminiApiKey.isNotBlank()) {
      chatModels[AiChatProvider.GEMINI] = buildGeminiModel()
    }

    return AiChatClients(chatModels)
  }

  private fun buildChatGptModel(): OpenAiResponsesChatModel {
    val options = OpenAiResponsesChatOptions.builder()
      .apiKey(chatGptApiKey)
      .timeout(CHATGPT_REPLY_TIMEOUT)
      .build()

    return OpenAiResponsesChatModel.builder()
      .options(options)
      .build()
  }

  private fun buildGeminiModel(): GoogleGenAiChatModel {
    val client = Client.builder()
      .apiKey(geminiApiKey)
      .build()

    return GoogleGenAiChatModel.builder()
      .genAiClient(client)
      .options(GoogleGenAiChatOptions.builder().build())
      .build()
  }
}
