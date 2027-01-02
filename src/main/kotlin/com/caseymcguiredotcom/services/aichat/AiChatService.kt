package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.lib.withSecurityContextOnIo
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.library.DocumentService
import entkt.query.OrderDirection
import entkt.query.Predicate
import entkt.query.isNotNull
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.query.requireLoaded
import entkt.runtime.result.visibleOrNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.Message
import org.springframework.ai.chat.messages.SystemMessage
import org.springframework.ai.chat.messages.UserMessage
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

private const val MAX_TITLE_LENGTH = 80

@Service
class AiChatService(
  private val aiChatClients: AiChatClients,
  private val aiChatTools: AiChatTools,
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val documentService: DocumentService,
) {
  companion object {
    const val MAX_DOCUMENTS_IN_A_CHAT = 20

    /**
     * Sent to the model ahead of every chat, and not saved with the chat's messages, so that a
     * change to the wording reaches chats that already exist.
     */
    private const val INSTRUCTIONS =
      "You are the assistant in a personal chat app. The user has a library of uploaded PDF documents, " +
      "mostly books, which you can search and read with the library tools. Use those tools when a question " +
      "is about the user's documents or could be answered from them, and answer from what you know " +
      "otherwise. When you use what a document says, name the document and the page it is on. When the " +
      "library has nothing on the question, say so instead of guessing what the documents say. " +
      "Your replies are shown as Markdown. Use it where it helps, with a fenced code block for code. " +
      "Do not write HTML or LaTeX, which are not drawn."
  }

  fun getConversationsForCurrentUser(
    cursor: ChatListPosition? = null,
    limit: Int = 10,
    pageDirection: PageDirection = PageDirection.DESC,
    answeringFromAssetId: Long? = null,
  ): List<AiChat> {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val direction = orderDirection(descending = pageDirection == PageDirection.DESC)
    return entClient.aiChats
      .query {
        where(AiChat.userId eq userId)
        if (answeringFromAssetId != null) {
          where(AiChat.documents.has { where(Asset.id eq answeringFromAssetId) })
        }
        if (cursor != null) {
          where(chatsPastCursor(cursor, direction))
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

  fun findNewestMessageWithModel(conversationId: UUID): AiChatMessage? {
    val chat = findByConversationId(conversationId)
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")

    return entClient.aiChatMessages
      .query {
        where(AiChatMessage.chatId eq chat.id)
        where(AiChatMessage.model.isNotNull())
        orderBy(AiChatMessage.id.desc())
      }
      .firstOrNull(sessionService.getViewerContext())
      .getOrThrow()
  }

  /** The documents a chat answers from, oldest upload first. */
  fun fetchDocumentsOfChat(conversationId: UUID): List<Asset> {
    val chat = entClient.aiChats.indexes
      .conversationId(conversationId)
      .query {
        loadDocuments {
          // Only assets that are documents: those with a metadata row.
          where(Asset.metadata.exists())
          orderBy(Asset.id.asc())
          loadMetadata()
        }
      }
      .firstOrNull(sessionService.getViewerContext())
      .visibleOrNull()
      .getOrThrow()
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")

    return chat.edges.documents.requireLoaded()
  }

  fun findByConversationId(
    conversationId: UUID
  ): AiChat? {
    return findChat(conversationId, sessionService.getViewerContext())
  }

  fun sendMessageStream(
    conversationId: String?,
    message: String,
    modelChoice: AiChatModelChoice,
    documentAssetIds: List<Long>,
  ): Flow<ChatStreamEvent> = flow {
    val userId = sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    validateChatDocuments(conversationId, documentAssetIds)
    val viewerContext = sessionService.getViewerContext()
    val chatClient = getClient(modelChoice)

    val [chat, userMessage] = withSecurityContextOnIo {
      val chat = findOrCreateChat(conversationId, message, documentAssetIds.distinct(), userId, viewerContext)
      chat to appendUserMessage(chat, message, viewerContext)
    }

    emit(ChatStreamEvent.Started(chat.conversationId))

    val history = withSecurityContextOnIo {
      fetchHistory(chat, viewerContext)
    }

    val replyText = StringBuilder()
    val thinkingSummary = StringBuilder()

    chatClient.prompt()
      .options(buildRequestOptions(modelChoice))
      .system(INSTRUCTIONS)
      .tools(aiChatTools.buildToolsRunningAsCurrentViewer())
      .messages(history)
      .stream()
      .chatResponse()
      .asFlow()
      .collect { response ->
        for (event in convertResponseToStreamEvents(chat.conversationId, response)) {
          when (event) {
            is ChatStreamEvent.ThinkingChunk -> thinkingSummary.append(event.delta)
            is ChatStreamEvent.Chunk -> replyText.append(event.delta)
            is ChatStreamEvent.Started, is ChatStreamEvent.Complete -> Unit
          }

          emit(event)
        }
      }

    val assistantMessage = withSecurityContextOnIo {
      appendAssistantMessage(chat, replyText.toString(), thinkingSummary.toString(), modelChoice, viewerContext)
    }
    emit(ChatStreamEvent.Complete(chat, userMessage, assistantMessage))
  }

  /**
   * Turns one piece of a streamed reply into the events to send for it.
   *
   * Most pieces hold either thinking or text, so they give one event. Some hold neither, such as
   * a piece with only a tool call or a token count, and give no event. Gemini may send a piece
   * that holds both, and then it gives two.
   */
  private fun convertResponseToStreamEvents(conversationId: UUID, response: ChatResponse): List<ChatStreamEvent> {
    val replyPiece = response.result?.output ?: return emptyList()

    val thinkingDelta = readThinking(replyPiece)
    val textDelta = replyPiece.text.orEmpty()

    return buildList {
      if (thinkingDelta.isNotEmpty()) {
        add(ChatStreamEvent.ThinkingChunk(conversationId, thinkingDelta))
      }

      if (textDelta.isNotEmpty()) {
        add(ChatStreamEvent.Chunk(conversationId, textDelta))
      }
    }
  }

  /**
   * The thinking a piece of a reply carries. A provider puts it in a reasoning part's text or, when
   * it only gives a summary, in the part's summary.
   */
  private fun readThinking(replyPiece: AssistantMessage): String {
    return replyPiece.reasoning.joinToString("") { part ->
      part.text?.ifEmpty { null } ?: part.summary.orEmpty()
    }
  }

  private fun validateChatDocuments(conversationId: String?, documentAssetIds: List<Long>) {
    val isChangingAnExistingChat = conversationId != null && documentAssetIds.isNotEmpty()

    if (isChangingAnExistingChat) {
      throw InvalidAiChatDocumentsException(InvalidAiChatDocumentsException.Reason.DOCUMENTS_CANNOT_CHANGE)
    }

    if (documentAssetIds.distinct().size > MAX_DOCUMENTS_IN_A_CHAT) {
      throw InvalidAiChatDocumentsException(InvalidAiChatDocumentsException.Reason.TOO_MANY_DOCUMENTS)
    }
  }

  private fun requireDocumentsExist(documentAssetIds: List<Long>) {
    val foundAssetIds = documentService.fetchDocumentsByIds(documentAssetIds).map { it.id }

    if (!foundAssetIds.containsAll(documentAssetIds)) {
      throw InvalidAiChatDocumentsException(InvalidAiChatDocumentsException.Reason.DOCUMENT_NOT_FOUND)
    }
  }

  private fun findOrCreateChat(
    conversationId: String?,
    firstMessage: String,
    documentAssetIds: List<Long>,
    userId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChat {
    if (conversationId == null) {
      return createChat(firstMessage, documentAssetIds, userId, viewerContext)
    }
    return findChat(UUID.fromString(conversationId), viewerContext)
      ?: throw EntityNotFoundException("Conversation not found: $conversationId")
  }

  private fun createChat(
    firstMessage: String,
    documentAssetIds: List<Long>,
    userId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChat {
    if (documentAssetIds.isNotEmpty()) {
      requireDocumentsExist(documentAssetIds)
    }

    return entClient
      .withTransaction { tx ->
        val chat = tx.aiChats
          .create(
            conversationId = UUID.randomUUID(),
            title = firstMessage.take(MAX_TITLE_LENGTH),
            userId = userId,
          )
          .saveAndLoad(viewerContext)
          .orRollback()

        if (documentAssetIds.isNotEmpty()) {
          tx.aiChats
            .update(chat.id) {
              documents.set(documentAssetIds)
            }
            .save(viewerContext)
            .orRollback()
        }

        chat
      }
      .getOrThrow()
  }

  private fun findChat(conversationId: UUID, viewerContext: ViewerContext<AppViewer>): AiChat? {
    return entClient.aiChats.indexes
      .conversationId(conversationId)
      .find(viewerContext)
      .visibleOrNull()
      .getOrThrow()
  }

  private fun chatsPastCursor(cursor: ChatListPosition, direction: OrderDirection): Predicate<AiChat> {
    if (direction == OrderDirection.DESC) {
      return (AiChat.updatedAt lt cursor.updatedAt) or
        ((AiChat.updatedAt eq cursor.updatedAt) and (AiChat.conversationId lt cursor.conversationId))
    }
    return (AiChat.updatedAt gt cursor.updatedAt) or
      ((AiChat.updatedAt eq cursor.updatedAt) and (AiChat.conversationId gt cursor.conversationId))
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

  private fun getClient(modelChoice: AiChatModelChoice): ChatClient {
    return aiChatClients.findClient(modelChoice.model.provider)
      ?: throw AiChatModelNotAvailableException(modelChoice.model)
  }

  private fun appendUserMessage(
    chat: AiChat,
    content: String,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChatMessage {
    return appendMessage(
      chat = chat,
      role = AiChatMessageRole.USER,
      content = content,
      thinkingSummary = null,
      modelChoice = null,
      viewerContext = viewerContext,
    )
  }

  private fun appendAssistantMessage(
    chat: AiChat,
    content: String,
    thinkingSummary: String,
    modelChoice: AiChatModelChoice,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChatMessage {
    return appendMessage(
      chat = chat,
      role = AiChatMessageRole.ASSISTANT,
      content = content,
      thinkingSummary = thinkingSummary.ifEmpty { null },
      modelChoice = modelChoice,
      viewerContext = viewerContext,
    )
  }

  private fun appendMessage(
    chat: AiChat,
    role: AiChatMessageRole,
    content: String,
    thinkingSummary: String?,
    modelChoice: AiChatModelChoice?,
    viewerContext: ViewerContext<AppViewer>,
  ): AiChatMessage {
    return entClient
      .withTransaction { tx ->
        val appendedMessage = tx.aiChatMessages
          .create(
            role = role,
            content = content,
            chatId = chat.id,
          ) {
            model = modelChoice?.model
            effort = modelChoice?.effort
            this.thinkingSummary = thinkingSummary
          }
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

enum class PageDirection {
  ASC,
  DESC
}
