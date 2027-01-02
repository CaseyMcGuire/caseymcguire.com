package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import entkt.runtime.privacy.ViewerContext
import java.time.Instant
import java.util.UUID
import org.springframework.stereotype.Component

@Component
class TestChats(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test chat setup")

  fun createChat(
    owner: User,
    updatedAt: Instant = Instant.now(),
    conversationId: UUID = UUID.randomUUID(),
  ): AiChat {
    return entClient.aiChats
      .create(
        conversationId = conversationId,
        title = "chat-${UUID.randomUUID()}",
        userId = owner.id,
      ) {
        this.updatedAt = updatedAt
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun addDocument(chat: AiChat, asset: Asset) {
    entClient
      .withTransaction { tx ->
        tx.aiChats
          .update(chat.id) {
            documents.add(asset.id)
          }
          .save(setupContext)
          .orRollback()
      }
      .getOrThrow()
  }

  fun createMessage(chat: AiChat, role: AiChatMessageRole, content: String): AiChatMessage {
    return entClient.aiChatMessages
      .create(
        role = role,
        content = content,
        chatId = chat.id,
      )
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createAssistantMessage(
    chat: AiChat,
    content: String,
    model: AiChatModel,
    effort: String?,
  ): AiChatMessage {
    return entClient.aiChatMessages
      .create(
        role = AiChatMessageRole.ASSISTANT,
        content = content,
        chatId = chat.id,
      ) {
        this.model = model
        this.effort = effort
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun findChat(conversationId: UUID): AiChat? {
    return entClient.aiChats.indexes
      .conversationId(conversationId)
      .find(setupContext)
      .getOrThrow()
  }

  fun fetchChatsOf(user: User): List<AiChat> {
    return entClient.aiChats
      .query {
        where(AiChat.userId eq user.id)
      }
      .all(setupContext)
      .getOrThrow()
  }

  fun fetchMessages(chat: AiChat): List<AiChatMessage> {
    return entClient.aiChatMessages
      .query {
        where(AiChatMessage.chatId eq chat.id)
        orderBy(AiChatMessage.id.asc())
      }
      .all(setupContext)
      .getOrThrow()
  }
}
