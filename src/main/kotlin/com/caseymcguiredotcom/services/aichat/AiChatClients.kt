package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.model.ChatModel

class AiChatClients(
  chatModels: Map<AiChatProvider, ChatModel>,
) {
  private val clients: Map<AiChatProvider, ChatClient> = chatModels.mapValues { entry ->
    ChatClient.builder(entry.value).build()
  }

  fun getAvailableModels(): List<AiChatModel> {
    return AiChatModel.entries.filter { it.provider in clients }
  }

  fun findClient(provider: AiChatProvider): ChatClient? {
    return clients[provider]
  }
}
