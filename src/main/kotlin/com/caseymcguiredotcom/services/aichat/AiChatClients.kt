package com.caseymcguiredotcom.services.aichat

import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.model.ChatModel

class AiChatClients(
  chatModels: Map<AiChatProvider, ChatModel>,
) {
  private val clients: Map<AiChatProvider, ChatClient> = chatModels.mapValues { entry ->
    ChatClient.builder(entry.value).build()
  }

  fun getAvailableProviders(): List<AiChatProvider> {
    return AiChatProvider.entries.filter { it in clients }
  }

  fun findClient(provider: AiChatProvider): ChatClient? {
    return clients[provider]
  }
}
