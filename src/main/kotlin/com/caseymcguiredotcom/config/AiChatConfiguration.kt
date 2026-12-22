package com.caseymcguiredotcom.config

import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.services.aichat.AiChatProvider
import com.google.genai.Client
import org.springframework.ai.anthropic.AnthropicChatModel
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.google.genai.GoogleGenAiChatModel
import org.springframework.ai.google.genai.GoogleGenAiChatOptions
import org.springframework.ai.openai.OpenAiChatModel
import org.springframework.ai.openai.OpenAiChatOptions
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
open class AiChatConfiguration(
  @Value("\${aichat.chatgpt.api-key:}") private val chatGptApiKey: String,
  @Value("\${aichat.chatgpt.model}") private val chatGptModel: String,
  @Value("\${aichat.gemini.api-key:}") private val geminiApiKey: String,
  @Value("\${aichat.gemini.model}") private val geminiModel: String,
) {

  @Bean
  fun chatClient(anthropicChatModel: AnthropicChatModel): ChatClient {
    return ChatClient.builder(anthropicChatModel).build()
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

  private fun buildChatGptModel(): OpenAiChatModel {
    val options = OpenAiChatOptions.builder()
      .apiKey(chatGptApiKey)
      .model(chatGptModel)
      .build()

    return OpenAiChatModel.builder()
      .options(options)
      .build()
  }

  private fun buildGeminiModel(): GoogleGenAiChatModel {
    val client = Client.builder()
      .apiKey(geminiApiKey)
      .build()

    val options = GoogleGenAiChatOptions.builder()
      .model(geminiModel)
      .build()

    return GoogleGenAiChatModel.builder()
      .genAiClient(client)
      .options(options)
      .build()
  }
}
