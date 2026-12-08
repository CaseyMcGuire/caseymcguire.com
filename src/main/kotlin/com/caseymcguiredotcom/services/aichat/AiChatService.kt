package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.lib.withSecurityContextOnIo
import com.caseymcguiredotcom.services.SessionService
import entkt.query.OrderDirection
import entkt.query.Predicate
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.visibleOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.SystemMessage
import org.springframework.ai.chat.messages.UserMessage
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

private const val MAX_TITLE_LENGTH = 80

@Service
class AiChatService(
  private val chatClient: ChatClient,
  private val entClient: EntClient,
  private val sessionService: SessionService,
) {

  fun sendMessage(conversationId: String?, message: String): ChatResult {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val viewerContext = sessionService.getViewerContext()

    val chat = findOrCreateChat(conversationId, message, userId, viewerContext)
    val history = fetchHistory(chat, viewerContext)

    val reply = chatClient.prompt()
      .messages(history)
      .user(message)
      .call()
      .content() ?: error("AI returned no content")

    val userMessage = appendMessage(chat, AiChatMessageRole.USER, message, viewerContext)
    val assistantMessage = appendMessage(chat, AiChatMessageRole.ASSISTANT, reply, viewerContext)

    return ChatResult(chat.conversationId.toString(), userMessage, assistantMessage)
  }

  fun getConversationsForCurrentUser(
    conversationId: UUID? = null,
    limit: Int = 10,
    pageDirection: PageDirection = PageDirection.DESC,
  ): List<AiChat> {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val cursorChat = findCursorChat(conversationId)
    val direction = orderDirection(descending = pageDirection == PageDirection.DESC)
    return entClient.aiChats
      .query {
        where(AiChat.userId eq userId)
        if (cursorChat != null) {
          where(chatsPastCursor(cursorChat, direction))
        }
        orderBy(AiChat.updatedAt.order(direction))
        orderBy(AiChat.conversationId.order(direction))
        limit(limit)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getMessagesForConversation(
    conversationId: UUID,
    cursorMessageId: Long? = null,
    limit: Int = 20,
    descending: Boolean = false,
  ): List<AiChatMessage> {
    val chat = findByConversationId(conversationId)
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")
    val direction = orderDirection(descending)
    return entClient.aiChatMessages
      .query {
        where(AiChatMessage.chatId eq chat.id)
        if (cursorMessageId != null) {
          where(messagesPastCursor(cursorMessageId, direction))
        }
        orderBy(AiChatMessage.id.order(direction))
        limit(limit)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun findByConversationId(
    conversationId: UUID
  ): AiChat? {
    return findChat(conversationId, sessionService.getViewerContext())
  }

  fun sendMessageStream(
    conversationId: String?,
    message: String,
  ): Flow<ChatStreamEvent> = flow {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val viewerContext = sessionService.getViewerContext()

    val (chat, userMessage) = withSecurityContextOnIo {
      val chat = findOrCreateChat(conversationId, message, userId, viewerContext)
      chat to appendMessage(chat, AiChatMessageRole.USER, message, viewerContext)
    }

    emit(ChatStreamEvent.Started(chat.conversationId))

    val history = withSecurityContextOnIo {
      fetchHistory(chat, viewerContext)
    }

    val accumulator = StringBuilder()
    chatClient.prompt()
      .messages(history)
      .stream()
      .content()
      .asFlow()
      .collect { delta ->
        accumulator.append(delta)
        emit(ChatStreamEvent.Chunk(chat.conversationId, delta))
      }

    val assistantMessage = withSecurityContextOnIo {
      appendMessage(chat, AiChatMessageRole.ASSISTANT, accumulator.toString(), viewerContext)
    }
    emit(ChatStreamEvent.Complete(chat.conversationId, userMessage, assistantMessage))
  }

  private fun findOrCreateChat(
    conversationId: String?,
    firstMessage: String,
    userId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChat {
    if (conversationId == null) {
      return createChat(firstMessage, userId, viewerContext)
    }
    return findChat(UUID.fromString(conversationId), viewerContext)
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")
  }

  private fun createChat(
    firstMessage: String,
    userId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChat {
    return entClient.aiChats
      .create(
        conversationId = UUID.randomUUID(),
        title = firstMessage.take(MAX_TITLE_LENGTH),
        userId = userId,
      )
      .saveAndLoad(viewerContext)
      .getOrThrow()
  }

  private fun findChat(conversationId: UUID, viewerContext: ViewerContext<AppViewer>): AiChat? {
    return entClient.aiChats.indexes
      .conversationId(conversationId)
      .find(viewerContext)
      .visibleOrNull()
      .getOrThrow()
  }

  private fun findCursorChat(conversationId: UUID?): AiChat? {
    if (conversationId == null) {
      return null
    }
    return findByConversationId(conversationId)
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")
  }

  private fun chatsPastCursor(cursorChat: AiChat, direction: OrderDirection): Predicate<AiChat> {
    if (direction == OrderDirection.DESC) {
      return (AiChat.updatedAt lt cursorChat.updatedAt) or
        ((AiChat.updatedAt eq cursorChat.updatedAt) and (AiChat.conversationId lt cursorChat.conversationId))
    }
    return (AiChat.updatedAt gt cursorChat.updatedAt) or
      ((AiChat.updatedAt eq cursorChat.updatedAt) and (AiChat.conversationId gt cursorChat.conversationId))
  }

  private fun messagesPastCursor(cursorMessageId: Long, direction: OrderDirection): Predicate<AiChatMessage> {
    if (direction == OrderDirection.DESC) {
      return AiChatMessage.id lt cursorMessageId
    }
    return AiChatMessage.id gt cursorMessageId
  }

  private fun orderDirection(descending: Boolean): OrderDirection {
    if (descending) {
      return OrderDirection.DESC
    }
    return OrderDirection.ASC
  }

  private fun fetchHistory(chat: AiChat, viewerContext: ViewerContext<AppViewer>): List<Message> {
    return entClient.aiChatMessages
      .query {
        where(AiChatMessage.chatId eq chat.id)
        orderBy(AiChatMessage.id.asc())
      }
      .all(viewerContext)
      .getOrThrow()
      .map { it.toSpringMessage() }
  }

  private fun appendMessage(
    chat: AiChat,
    role: AiChatMessageRole,
    content: String,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChatMessage {
    return entClient
      .withTransaction { tx ->
        val appendedMessage = tx.aiChatMessages
          .create(
            role = role,
            content = content,
            chatId = chat.id,
          )
          .saveAndLoad(viewerContext)
          .orRollback()
        tx.aiChats
          .update(chat.id) {
            updatedAt = Instant.now()
          }
          .save(viewerContext)
          .orRollback()
        appendedMessage
      }
      .getOrThrow()
  }

  private fun AiChatMessage.toSpringMessage(): Message = when (role) {
    AiChatMessageRole.USER -> UserMessage(content)
    AiChatMessageRole.ASSISTANT -> AssistantMessage(content)
    AiChatMessageRole.SYSTEM -> SystemMessage(content)
    AiChatMessageRole.TOOL -> error("Cannot reconstruct tool messages from text alone")
  }
}

data class ChatResult(
  val conversationId: String,
  val userMessage: AiChatMessage,
  val assistantMessage: AiChatMessage,
)

sealed class ChatStreamEvent {
  abstract val conversationId: UUID
  data class Started(override val conversationId: UUID) : ChatStreamEvent()
  data class Chunk(override val conversationId: UUID, val delta: String) : ChatStreamEvent()
  data class Complete(
    override val conversationId: UUID,
    val userMessage: AiChatMessage,
    val assistantMessage: AiChatMessage,
  ) : ChatStreamEvent()
}

enum class PageDirection {
  ASC,
  DESC
}
