package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelInput
import com.caseymcguiredotcom.codegen.graphql.types.AiConversation
import com.caseymcguiredotcom.codegen.graphql.types.AiConversationConnection
import com.caseymcguiredotcom.codegen.graphql.types.AiConversationEdge
import com.caseymcguiredotcom.codegen.graphql.types.AiMessage
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageChunkEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageThinkingChunkEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageCompleteEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageErrorEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageConnection
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageEdge
import com.caseymcguiredotcom.codegen.graphql.types.ChatErrorCode
import com.caseymcguiredotcom.codegen.graphql.types.PageInfo
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.SecurityContextElement
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.CursorService
import com.caseymcguiredotcom.services.aichat.AiChatModelNotAvailableException
import com.caseymcguiredotcom.services.aichat.AiChatService
import com.caseymcguiredotcom.services.aichat.ChatListPosition
import com.caseymcguiredotcom.services.aichat.PageDirection
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsData
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsQuery
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageRole
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageStartedEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageStreamEvent
import com.caseymcguiredotcom.services.aichat.ChatStreamEvent
import com.caseymcguiredotcom.services.aichat.InvalidAiChatDocumentsException
import com.netflix.graphql.dgs.DgsSubscription
import com.netflix.graphql.dgs.InputArgument
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2MessageModel
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6MessageModel
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6MessageModel
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5MessageModel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraReasoningEffort
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolReasoningEffort
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactor.asFlux
import org.slf4j.LoggerFactory
import reactor.core.publisher.Flux
import java.time.Instant
import java.util.UUID
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset
import com.caseymcguiredotcom.codegen.graphql.types.Document as GqlDocument

private const val MAX_PAGE_SIZE = 100
private const val DEFAULT_PAGE_SIZE = 10
private const val MODEL_NOT_AVAILABLE_MESSAGE = "That model isn't available right now. Please pick another."

@DgsComponent
class ChatDataFetcher(
  private val aiChatService: AiChatService,
  private val cursorService: CursorService,
  private val globalIdCodec: GlobalIdCodec,
) {

  private val log = LoggerFactory.getLogger(ChatDataFetcher::class.java)

  @DgsQuery(field = DgsConstants.QUERY.AiConversations)
  fun getAiChatConversations(
    first: Int?,
    after: String?,
    last: Int?,
    before: String?,
  ): AiConversationConnection {
    require(!(first != null && last != null)) { "Cannot specify both `first` and `last`" }
    require(!(first != null && before != null)) { "`before` requires `last`, not `first`" }
    require(!(last != null && after != null)) { "`after` requires `first`, not `last`" }

    val [descending, pageSize] =
      when {
        first != null -> Pair(true, first)
        last != null -> Pair(false, last)
        else -> Pair(true, DEFAULT_PAGE_SIZE)
      }
    require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }

    val requestedCursor = (after ?: before)?.let {
      cursorService.decode(it, AiConversationCursor::class.java)
    }

    val fetched = aiChatService.getConversationsForCurrentUser(
      cursor = requestedCursor?.toChatListPosition(),
      limit = pageSize + 1,
      pageDirection = if (descending) PageDirection.DESC else PageDirection.ASC,
    )

    return toConversationConnection(fetched, pageSize, descending)
  }

  @DgsData(parentType = DgsConstants.DOCUMENT.TYPE_NAME, field = DgsConstants.DOCUMENT.AiConversations)
  fun getDocumentAiConversations(
    dfe: DgsDataFetchingEnvironment,
    @InputArgument first: Int?,
    @InputArgument after: String?,
  ): AiConversationConnection {
    val pageSize = first ?: DEFAULT_PAGE_SIZE
    require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }

    val document = dfe.getSource<GqlDocument>() ?: error("Missing parent Document")
    val assetId = globalIdCodec.decodeLongOrNull(document.id, GqlAsset::class)
      ?: error("Document has an id that cannot be decoded: ${document.id}")

    val requestedCursor = after?.let {
      cursorService.decode(it, AiConversationCursor::class.java)
    }

    val fetched = aiChatService.getConversationsForCurrentUser(
      cursor = requestedCursor?.toChatListPosition(),
      limit = pageSize + 1,
      pageDirection = PageDirection.DESC,
      answeringFromAssetId = assetId,
    )

    return toConversationConnection(fetched, pageSize, descending = true)
  }

  private fun toConversationConnection(
    fetched: List<AiChat>,
    pageSize: Int,
    descending: Boolean,
  ): AiConversationConnection {
    val hasMore = fetched.size > pageSize
    val page = fetched.take(pageSize)
    val canonical = if (descending) page else page.reversed()

    val edges = canonical.map { chat ->
      val cursor = cursorService.encode(
        AiConversationCursor(
          updatedAt = chat.updatedAt,
          conversationId = chat.conversationId,
        )
      )
      AiConversationEdge(
        node = AiConversation(id = chat.conversationId.toString(), title = chat.title),
        cursor = cursor,
      )
    }

    return AiConversationConnection(
      pageInfo = PageInfo(
        hasNextPage = descending && hasMore,
        hasPreviousPage = !descending && hasMore,
        startCursor = edges.firstOrNull()?.cursor,
        endCursor = edges.lastOrNull()?.cursor,
      ),
      edges = edges,
    )
  }

  @DgsQuery(field = DgsConstants.QUERY.AiConversation)
  fun getAiConversation(@InputArgument id: String): AiConversation? {
    val chat = aiChatService.findByConversationId(UUID.fromString(id)) ?: return null
    return AiConversation(id = chat.conversationId.toString(), title = chat.title)
  }

  @DgsData(parentType = DgsConstants.AICONVERSATION.TYPE_NAME, field = DgsConstants.AICONVERSATION.LastUsedModel)
  fun getAiConversationLastUsedModel(dfe: DgsDataFetchingEnvironment): AiMessageModel? {
    val conversation = dfe.getSource<AiConversation>() ?: error("Missing parent AiConversation")
    val newestMessageWithModel = aiChatService.findNewestMessageWithModel(UUID.fromString(conversation.id))

    return newestMessageWithModel?.toGqlAiMessageModel()
  }

  @DgsData(parentType = DgsConstants.AICONVERSATION.TYPE_NAME, field = DgsConstants.AICONVERSATION.Messages)
  fun getAiConversationMessages(
    dfe: DgsDataFetchingEnvironment,
    @InputArgument first: Int?,
    @InputArgument after: String?,
    @InputArgument last: Int?,
    @InputArgument before: String?,
  ): AiMessageConnection {
    require(!(first != null && last != null)) { "Cannot specify both `first` and `last`" }
    require(!(first != null && before != null)) { "`before` requires `last`, not `first`" }
    require(!(last != null && after != null)) { "`after` requires `first`, not `last`" }

    val [backward, pageSize] = when {
      first != null -> Pair(false, first)
      last != null -> Pair(true, last)
      else -> Pair(false, DEFAULT_PAGE_SIZE)
    }
    require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }

    val cursorMessageId = (after ?: before)?.let {
      cursorService.decode(it, AiMessageCursor::class.java).messageId
    }

    val conversation = dfe.getSource<AiConversation>() ?: error("Missing parent AiConversation")
    val fetched = aiChatService.getMessagesForConversation(
      conversationId = UUID.fromString(conversation.id),
      cursorMessageId = cursorMessageId,
      limit = pageSize + 1,
      descending = backward,
    )

    val hasMore = fetched.size > pageSize
    val page = fetched.take(pageSize)
    // Repo orders DESC when backward; flip back to canonical ASC for the wire format.
    val canonical = if (backward) page.reversed() else page

    val edges = canonical.map { message ->
      val node = message.toGqlAiMessage()
      AiMessageEdge(
        node = node,
        cursor = cursorService.encode(AiMessageCursor(messageId = message.id)),
      )
    }
    return AiMessageConnection(
      pageInfo = PageInfo(
        hasNextPage = !backward && hasMore,
        hasPreviousPage = backward && hasMore,
        startCursor = edges.firstOrNull()?.cursor,
        endCursor = edges.lastOrNull()?.cursor,
      ),
      edges = edges,
    )
  }

  @DgsSubscription(field = DgsConstants.SUBSCRIPTION.SendMessage)
  fun sendMessageStream(
    conversationId: String?,
    message: String,
    model: AiChatModelInput,
    documentIds: List<String>?,
  ): Flux<AiMessageStreamEvent> {
    val documentAssetIds = decodeDocumentIds(documentIds.orEmpty())
      ?: return Flux.just(toErrorEvent(InvalidAiChatDocumentsException.Reason.DOCUMENT_NOT_FOUND))

    return aiChatService.sendMessageStream(conversationId, message, toAiChatModelChoice(model), documentAssetIds)
      .map { event -> event.toGqlEvent() }
      .catch { e ->
        log.error("Failed to stream message", e)
        val event: AiMessageStreamEvent = when (e) {
          is InvalidAiChatDocumentsException -> toErrorEvent(e.reason)
          is UserNotLoggedInException -> AiMessageErrorEvent(
            errorCode = ChatErrorCode.NOT_LOGGED_IN,
            userFacingErrorMessage = "You're not logged in. Please log in and try again.",
          )
          is EntityNotFoundException -> AiMessageErrorEvent(
            errorCode = ChatErrorCode.CONVERSATION_NOT_FOUND,
            userFacingErrorMessage = e.message ?: "Conversation not found.",
          )
          is AiChatModelNotAvailableException -> AiMessageErrorEvent(
            errorCode = ChatErrorCode.MODEL_NOT_AVAILABLE,
            userFacingErrorMessage = MODEL_NOT_AVAILABLE_MESSAGE,
          )
          else -> AiMessageErrorEvent(
            errorCode = ChatErrorCode.UNKNOWN,
            userFacingErrorMessage = "Something went wrong. Please try again.",
          )
        }
        emit(event)
      }
      .asFlux(SecurityContextElement())
  }

  /** The asset ids the document ids stand for, or null when one of them is not a document id. */
  private fun decodeDocumentIds(documentIds: List<String>): List<Long>? {
    val assetIds = documentIds.mapNotNull { globalIdCodec.decodeLongOrNull(it, GqlAsset::class) }

    if (assetIds.size != documentIds.size) {
      return null
    }
    return assetIds
  }

  private fun toErrorEvent(reason: InvalidAiChatDocumentsException.Reason): AiMessageErrorEvent {
    return when (reason) {
      InvalidAiChatDocumentsException.Reason.DOCUMENT_NOT_FOUND -> AiMessageErrorEvent(
        errorCode = ChatErrorCode.DOCUMENT_NOT_FOUND,
        userFacingErrorMessage = "A document for this chat could not be found.",
      )
      InvalidAiChatDocumentsException.Reason.TOO_MANY_DOCUMENTS -> AiMessageErrorEvent(
        errorCode = ChatErrorCode.TOO_MANY_DOCUMENTS,
        userFacingErrorMessage = "A chat can answer from at most ${AiChatService.MAX_DOCUMENTS_IN_A_CHAT} documents.",
      )
      InvalidAiChatDocumentsException.Reason.DOCUMENTS_CANNOT_CHANGE -> AiMessageErrorEvent(
        errorCode = ChatErrorCode.DOCUMENTS_CANNOT_CHANGE,
        userFacingErrorMessage = "A chat's documents can't be changed after it has started.",
      )
    }
  }

  private fun ChatStreamEvent.toGqlEvent(): AiMessageStreamEvent = when (this) {
    is ChatStreamEvent.Started -> AiMessageStartedEvent(
      conversationId = conversationId.toString(),
    )
    is ChatStreamEvent.Chunk -> AiMessageChunkEvent(
      delta = delta,
    )
    is ChatStreamEvent.ThinkingChunk -> AiMessageThinkingChunkEvent(
      delta = delta,
    )
    is ChatStreamEvent.Complete -> AiMessageCompleteEvent(
      conversationId = conversationId.toString(),
      conversation = AiConversation(id = chat.conversationId.toString(), title = chat.title),
      userMessageEdge = userMessage.toAiMessageEdge(),
      assistantMessageEdge = assistantMessage.toAiMessageEdge(),
    )
  }

  private fun AiChatMessage.toGqlAiMessage(): AiMessage = AiMessage(
    id = id.toString(),
    role = role.toGqlRole(),
    content = content,
    createdAt = createdAt.toString(),
    model = toGqlAiMessageModel(),
    thinkingSummary = thinkingSummary,
  )

  private fun AiChatMessage.toGqlAiMessageModel(): AiMessageModel? {
    val model = model ?: return null

    return when (model) {
      AiChatModel.CLAUDE_FABLE_5_2 -> ClaudeFable5_2MessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        effort = parseStoredEffort<ClaudeFable5_2Effort>(effort),
      )
      AiChatModel.CLAUDE_OPUS_5_6 -> ClaudeOpus5_6MessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        effort = parseStoredEffort<ClaudeOpus5_6Effort>(effort),
      )
      AiChatModel.CLAUDE_SONNET_5_6 -> ClaudeSonnet5_6MessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        effort = parseStoredEffort<ClaudeSonnet5_6Effort>(effort),
      )
      AiChatModel.CLAUDE_HAIKU_5_5 -> ClaudeHaiku5_5MessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        effort = parseStoredEffort<ClaudeHaiku5_5Effort>(effort),
      )
      AiChatModel.GPT_6_3_ASTRA -> Gpt6_3AstraMessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        reasoningEffort = parseStoredEffort<Gpt6_3AstraReasoningEffort>(effort),
      )
      AiChatModel.GPT_6_2_SOL -> Gpt6_2SolMessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        reasoningEffort = parseStoredEffort<Gpt6_2SolReasoningEffort>(effort),
      )
      AiChatModel.GEMINI_4_CARBON -> Gemini4CarbonMessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        thinkingLevel = parseStoredEffort<Gemini4CarbonThinkingLevel>(effort),
      )
      AiChatModel.GEMINI_4_NEON -> Gemini4NeonMessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        thinkingLevel = parseStoredEffort<Gemini4NeonThinkingLevel>(effort),
      )
      AiChatModel.GEMINI_HELIUM -> GeminiHeliumMessageModel(
        label = model.label,
        effortLabel = effort?.let { toEffortLabel(it) },
        thinkingLevel = parseStoredEffort<GeminiHeliumThinkingLevel>(effort),
      )
    }
  }

  private inline fun <reified Effort : Enum<Effort>> parseStoredEffort(storedEffort: String?): Effort? {
    if (storedEffort == null) {
      return null
    }

    return enumValues<Effort>().find { it.name.lowercase() == storedEffort }
      ?: error("Stored effort \"$storedEffort\" is not a ${Effort::class.simpleName}")
  }

  private fun AiChatMessage.toAiMessageEdge(): AiMessageEdge = AiMessageEdge(
    node = toGqlAiMessage(),
    cursor = cursorService.encode(AiMessageCursor(messageId = id)),
  )

  private fun AiChatMessageRole.toGqlRole(): AiMessageRole = when (this) {
    AiChatMessageRole.USER -> AiMessageRole.USER
    AiChatMessageRole.ASSISTANT -> AiMessageRole.ASSISTANT
    AiChatMessageRole.SYSTEM -> AiMessageRole.SYSTEM
    AiChatMessageRole.TOOL -> AiMessageRole.TOOL
  }

  data class AiConversationCursor(
    val updatedAt: Instant,
    val conversationId: UUID,
  ) {
    fun toChatListPosition(): ChatListPosition {
      return ChatListPosition(
        updatedAt = updatedAt,
        conversationId = conversationId,
      )
    }
  }

  data class AiMessageCursor(
    val messageId: Long,
  )
}
