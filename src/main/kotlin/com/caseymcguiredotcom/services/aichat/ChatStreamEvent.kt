package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import java.util.UUID

/**
 * One step of a reply that is sent to the viewer as it arrives.
 */
sealed interface ChatStreamEvent {
  val conversationId: UUID

  data class Started(override val conversationId: UUID) : ChatStreamEvent

  data class ThinkingChunk(override val conversationId: UUID, val delta: String) : ChatStreamEvent

  data class Chunk(override val conversationId: UUID, val delta: String) : ChatStreamEvent

  data class Complete(
    val chat: AiChat,
    val userMessage: AiChatMessage,
    val assistantMessage: AiChatMessage,
  ) : ChatStreamEvent {
    override val conversationId: UUID = chat.conversationId
  }
}
