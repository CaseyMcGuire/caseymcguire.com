package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageModel
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelInput
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Input
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraInput
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Input
import com.caseymcguiredotcom.codegen.graphql.types.AiConversation
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageChunkEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageThinkingChunkEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageCompleteEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageConnection
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageErrorEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageRole
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageStartedEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageStreamEvent
import com.caseymcguiredotcom.codegen.graphql.types.ChatErrorCode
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
import com.caseymcguiredotcom.codegen.graphql.types.FailedChatResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulChatResponse
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.InvalidCursorException
import com.caseymcguiredotcom.services.CursorService
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.services.aichat.AiChatService
import com.caseymcguiredotcom.services.aichat.AiChatTools
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import graphql.schema.DataFetchingEnvironmentImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.ai.chat.messages.MessageType
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant
import java.util.UUID

class ChatDataFetcherIntegrationTest @Autowired constructor(
  private val sessionService: SessionService,
  private val cursorService: CursorService,
  private val entClient: EntClient,
  private val applicationContext: ApplicationContext,
  private val testUsers: TestUsers,
  private val testChats: TestChats,
  private val aiChatTools: AiChatTools,
  private val jdbcTemplate: JdbcTemplate,
) : AbstractIntegrationTest() {

  private val chatModel = FakeChatModel()
  private val chatDataFetcher = ChatDataFetcher(
    AiChatService(AiChatClients(mapOf(AiChatProvider.CLAUDE to chatModel)), aiChatTools, entClient, sessionService),
    cursorService,
  )

  private val sonnet = AiChatModelInput(claudeSonnet5_6 = ClaudeSonnet5_6Input())
  private val astra = AiChatModelInput(gpt6_3Astra = Gpt6_3AstraInput())

  private val firstMoment = Instant.parse("2026-01-01T00:00:00Z")

  @Test
  fun `sendMessage returns the conversation and both messages`() {
    testUsers.logInAsAdmin()

    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", sonnet) as SuccessfulChatResponse

    assertThat(testChats.findChat(UUID.fromString(response.conversationId))).isNotNull
    assertThat(response.userMessageEdge.node.role).isEqualTo(AiMessageRole.USER)
    assertThat(response.userMessageEdge.node.content).isEqualTo("Hello")
    assertThat(response.assistantMessageEdge.node.role).isEqualTo(AiMessageRole.ASSISTANT)
    assertThat(response.assistantMessageEdge.node.content).isEqualTo(chatModel.reply)
  }

  @Test
  fun `a message's created-at is UTC text`() {
    testUsers.logInAsAdmin()

    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", sonnet) as SuccessfulChatResponse

    val createdAt = response.userMessageEdge.node.createdAt
    assertThat(createdAt).endsWith("Z")
    assertThat(Instant.parse(createdAt)).isBetween(Instant.now().minusSeconds(60), Instant.now())
  }

  @Test
  fun `sendMessage tells an anonymous viewer to log in`() {
    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", sonnet)

    assertThat(response).isEqualTo(
      FailedChatResponse(
        errorCode = ChatErrorCode.NOT_LOGGED_IN,
        userFacingErrorMessage = "You're not logged in. Please log in and try again.",
      )
    )
  }

  @Test
  fun `sendMessage reports a conversation the viewer cannot load as not found`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()

    val response = chatDataFetcher.sendMessage(otherUsersChat.conversationId.toString(), "Hello", sonnet)

    assertThat((response as FailedChatResponse).errorCode).isEqualTo(ChatErrorCode.CONVERSATION_NOT_FOUND)
  }

  @Test
  fun `sendMessage reports a model whose provider is not set up as not available`() {
    val admin = testUsers.logInAsAdmin()

    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", astra)

    assertThat((response as FailedChatResponse).errorCode).isEqualTo(ChatErrorCode.MODEL_NOT_AVAILABLE)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `sendMessage records the chosen model on the assistant message`() {
    testUsers.logInAsAdmin()
    val opusAtHigh = AiChatModelInput(claudeOpus5_6 = ClaudeOpus5_6Input(effort = ClaudeOpus5_6Effort.HIGH))

    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", opusAtHigh)

    val assistantMessage = (response as SuccessfulChatResponse).assistantMessageEdge.node
    assertThat(assistantMessage.model).isEqualTo(ClaudeOpus5_6MessageModel(label = "Claude Opus 5.6", effortLabel = "High", effort = ClaudeOpus5_6Effort.HIGH))
  }

  @Test
  fun `the stream reports a model whose provider is not set up as not available`() {
    val admin = testUsers.logInAsAdmin()

    val events = collectStream(conversationId = null, message = "Hello", model = astra)

    assertThat((events.single() as AiMessageErrorEvent).errorCode).isEqualTo(ChatErrorCode.MODEL_NOT_AVAILABLE)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `sendMessage reports an unknown error to a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = chatDataFetcher.sendMessage(conversationId = null, message = "Hello", sonnet)

    assertThat((response as FailedChatResponse).errorCode).isEqualTo(ChatErrorCode.UNKNOWN)
  }

  @Test
  fun `aiConversations pages most recently updated first with cursors`() {
    val admin = testUsers.logInAsAdmin()
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))

    val firstPage = chatDataFetcher.getAiChatConversations(first = 2, after = null, last = null, before = null)
    val secondPage = chatDataFetcher.getAiChatConversations(
      first = 2,
      after = firstPage.pageInfo.endCursor,
      last = null,
      before = null,
    )

    assertThat(firstPage.edges.map { it.node.id }).containsExactly(newestChat.publicId(), middleChat.publicId())
    assertThat(firstPage.pageInfo.hasNextPage).isTrue()
    assertThat(secondPage.edges.map { it.node.id }).containsExactly(oldestChat.publicId())
    assertThat(secondPage.pageInfo.hasNextPage).isFalse()
  }

  @Test
  fun `aiConversations returns the ten most recently updated when no page size is given`() {
    val admin = testUsers.logInAsAdmin()
    val elevenChats = (0L..10L).map { testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(it)) }

    val page = chatDataFetcher.getAiChatConversations(first = null, after = null, last = null, before = null)

    assertThat(page.edges.map { it.node.id })
      .containsExactlyElementsOf(elevenChats.reversed().take(10).map { it.publicId() })
    assertThat(page.pageInfo.hasNextPage).isTrue()
  }

  @Test
  fun `aiConversations pages backward before a cursor`() {
    val admin = testUsers.logInAsAdmin()
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))
    val everyChat = chatDataFetcher.getAiChatConversations(first = 3, after = null, last = null, before = null)
    val oldestChatCursor = everyChat.edges.last().cursor

    val page = chatDataFetcher.getAiChatConversations(first = null, after = null, last = 1, before = oldestChatCursor)

    assertThat(everyChat.edges.last().node.id).isEqualTo(oldestChat.publicId())
    assertThat(page.edges.map { it.node.id }).containsExactly(middleChat.publicId())
    assertThat(page.pageInfo.hasPreviousPage).isTrue()
    assertThat(everyChat.edges.first().node.id).isEqualTo(newestChat.publicId())
  }

  @Test
  fun `the next page resumes where the last one ended even if that chat has been updated since`() {
    val admin = testUsers.logInAsAdmin()
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val firstPage = chatDataFetcher.getAiChatConversations(first = 2, after = null, last = null, before = null)

    chatDataFetcher.sendMessage(conversationId = middleChat.publicId(), message = "Hello", sonnet)
    val secondPage = chatDataFetcher.getAiChatConversations(
      first = 2,
      after = firstPage.pageInfo.endCursor,
      last = null,
      before = null,
    )

    assertThat(firstPage.edges.map { it.node.id }).containsExactly(newestChat.publicId(), middleChat.publicId())
    assertThat(secondPage.edges.map { it.node.id }).containsExactly(oldestChat.publicId())
  }

  @Test
  fun `pages chats that share an updated-at down to the microsecond exactly once`() {
    val admin = testUsers.logInAsAdmin()
    val sameMoment = Instant.parse("2026-01-01T00:00:00.123456Z")
    val chats = listOf(
      testChats.createChat(admin, updatedAt = sameMoment),
      testChats.createChat(admin, updatedAt = sameMoment),
    )

    val firstPage = chatDataFetcher.getAiChatConversations(first = 1, after = null, last = null, before = null)
    val secondPage = chatDataFetcher.getAiChatConversations(
      first = 1,
      after = firstPage.pageInfo.endCursor,
      last = null,
      before = null,
    )
    val thirdPage = chatDataFetcher.getAiChatConversations(
      first = 1,
      after = secondPage.pageInfo.endCursor,
      last = null,
      before = null,
    )

    assertThat((firstPage.edges + secondPage.edges).map { it.node.id })
      .containsExactlyInAnyOrderElementsOf(chats.map { it.publicId() })
    assertThat(thirdPage.edges).isEmpty()
  }

  @Test
  fun `rejects a cursor that carries no updated-at`() {
    testUsers.logInAsAdmin()
    val cursorWithoutUpdatedAt = cursorService.encode(mapOf("conversationId" to UUID.randomUUID().toString()))

    assertThatThrownBy {
      chatDataFetcher.getAiChatConversations(first = 2, after = cursorWithoutUpdatedAt, last = null, before = null)
    }.isInstanceOf(InvalidCursorException::class.java)
  }

  @Test
  fun `aiConversation returns the viewer's conversation and null for one they cannot load`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.logInAsAdmin()
    val ownChat = testChats.createChat(admin)

    assertThat(chatDataFetcher.getAiConversation(ownChat.publicId()))
      .isEqualTo(AiConversation(id = ownChat.publicId(), title = ownChat.title))
    assertThat(chatDataFetcher.getAiConversation(otherUsersChat.publicId())).isNull()
  }

  @Test
  fun `messages page forward with cursors`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val firstMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "first")
    val secondMessage = testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "second")
    val thirdMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "third")

    val firstPage = fetchMessages(chat, first = 2)
    val secondPage = fetchMessages(chat, first = 2, after = firstPage.pageInfo.endCursor)

    assertThat(firstPage.edges.map { it.node.id })
      .containsExactly(firstMessage.id.toString(), secondMessage.id.toString())
    assertThat(firstPage.pageInfo.hasNextPage).isTrue()
    assertThat(secondPage.edges.map { it.node.id }).containsExactly(thirdMessage.id.toString())
    assertThat(secondPage.pageInfo.hasNextPage).isFalse()
  }

  @Test
  fun `an assistant message says which model wrote it and at what effort`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createAssistantMessage(chat, "Two", AiChatModel.GPT_6_2_SOL, effort = "low")
    testChats.createAssistantMessage(chat, "Six", AiChatModel.CLAUDE_FABLE_5_2, effort = "xhigh")
    testChats.createAssistantMessage(chat, "Seven", AiChatModel.GPT_6_3_ASTRA, effort = "medium")
    testChats.createAssistantMessage(chat, "Eight", AiChatModel.CLAUDE_OPUS_5_6, effort = "max")
    testChats.createAssistantMessage(chat, "Nine", AiChatModel.CLAUDE_SONNET_5_6, effort = "high")
    testChats.createAssistantMessage(chat, "Ten", AiChatModel.CLAUDE_HAIKU_5_5, effort = "low")
    testChats.createAssistantMessage(chat, "Three", AiChatModel.GEMINI_4_CARBON, effort = "high")
    testChats.createAssistantMessage(chat, "Four", AiChatModel.GEMINI_4_NEON, effort = "low")
    testChats.createAssistantMessage(chat, "Five", AiChatModel.GEMINI_HELIUM, effort = "minimal")

    val models = fetchMessages(chat).edges.map { it.node.model }

    assertThat(models).containsExactly(
      Gpt6_2SolMessageModel(label = "GPT-6.2 Sol", effortLabel = "Low", reasoningEffort = Gpt6_2SolReasoningEffort.LOW),
      ClaudeFable5_2MessageModel(label = "Claude Fable 5.2", effortLabel = "Extra High", effort = ClaudeFable5_2Effort.XHIGH),
      Gpt6_3AstraMessageModel(label = "GPT-6.3 Astra", effortLabel = "Medium", reasoningEffort = Gpt6_3AstraReasoningEffort.MEDIUM),
      ClaudeOpus5_6MessageModel(label = "Claude Opus 5.6", effortLabel = "Max", effort = ClaudeOpus5_6Effort.MAX),
      ClaudeSonnet5_6MessageModel(label = "Claude Sonnet 5.6", effortLabel = "High", effort = ClaudeSonnet5_6Effort.HIGH),
      ClaudeHaiku5_5MessageModel(label = "Claude Haiku 5.5", effortLabel = "Low", effort = ClaudeHaiku5_5Effort.LOW),
      Gemini4CarbonMessageModel(label = "Gemini 4 Carbon", effortLabel = "High", thinkingLevel = Gemini4CarbonThinkingLevel.HIGH),
      Gemini4NeonMessageModel(label = "Gemini 4 Neon", effortLabel = "Low", thinkingLevel = Gemini4NeonThinkingLevel.LOW),
      GeminiHeliumMessageModel(label = "Gemini Helium", effortLabel = "Minimal", thinkingLevel = GeminiHeliumThinkingLevel.MINIMAL),
    )
  }

  @Test
  fun `an assistant message written at the default effort has no effort`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createAssistantMessage(chat, "Hi", AiChatModel.CLAUDE_SONNET_5_6, effort = null)

    val model = fetchMessages(chat).edges.single().node.model

    assertThat(model).isEqualTo(ClaudeSonnet5_6MessageModel(label = "Claude Sonnet 5.6", effortLabel = null, effort = null))
  }

  @Test
  fun `a stored effort the model does not accept is an error`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val message = testChats.createAssistantMessage(chat, "Hi", AiChatModel.GEMINI_4_CARBON, effort = "low")
    jdbcTemplate.update("UPDATE ai_chat_message SET effort = 'minimal' WHERE id = ?", message.id)

    assertThatThrownBy { fetchMessages(chat) }
      .isInstanceOf(IllegalStateException::class.java)
      .hasMessageContaining("minimal")
  }

  @Test
  fun `a message with no recorded model has no model`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createMessage(chat, AiChatMessageRole.USER, "Hello")
    testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "Hi")

    val models = fetchMessages(chat).edges.map { it.node.model }

    assertThat(models).containsExactly(null, null)
  }

  @Test
  fun `messages come ten at a time from the start when no page size is given`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val elevenMessages = (1..11).map { testChats.createMessage(chat, AiChatMessageRole.USER, "message $it") }

    val page = fetchMessages(chat)

    assertThat(page.edges.map { it.node.id })
      .containsExactlyElementsOf(elevenMessages.take(10).map { it.id.toString() })
    assertThat(page.pageInfo.hasNextPage).isTrue()
  }

  @Test
  fun `messages page backward from the end in their original order`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createMessage(chat, AiChatMessageRole.USER, "first")
    val secondMessage = testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "second")
    val thirdMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "third")

    val lastPage = fetchMessages(chat, last = 2)

    assertThat(lastPage.edges.map { it.node.id })
      .containsExactly(secondMessage.id.toString(), thirdMessage.id.toString())
    assertThat(lastPage.pageInfo.hasPreviousPage).isTrue()
  }

  @Test
  fun `streams the model's thinking as its own events`() {
    testUsers.logInAsAdmin()
    val thinkingModel = FakeChatModel(thinkingChunks = listOf("Weighing", " it up"))
    val fetcher = ChatDataFetcher(
      AiChatService(AiChatClients(mapOf(AiChatProvider.CLAUDE to thinkingModel)), aiChatTools, entClient, sessionService),
      cursorService,
    )

    val events = fetcher.sendMessageStream(conversationId = null, message = "Hello", sonnet).collectList().block()!!

    assertThat(events.filterIsInstance<AiMessageThinkingChunkEvent>().map { it.delta }).containsExactly("Weighing", " it up")
    assertThat(events.filterIsInstance<AiMessageChunkEvent>().map { it.delta }).containsExactly("Hello", " there")
    val complete = events.last() as AiMessageCompleteEvent
    assertThat(complete.assistantMessageEdge.node.thinkingSummary).isEqualTo("Weighing it up")
    assertThat(complete.userMessageEdge.node.thinkingSummary).isNull()
  }

  @Test
  fun `streams a reply into a new conversation and saves both messages`() {
    testUsers.logInAsAdmin()

    val events = collectStream(conversationId = null, message = "Hello")

    val started = events.first() as AiMessageStartedEvent
    val complete = events.last() as AiMessageCompleteEvent
    val chat = testChats.findChat(UUID.fromString(started.conversationId))!!
    assertThat(events.filterIsInstance<AiMessageChunkEvent>().map { it.delta }).containsExactly("Hello", " there")
    assertThat(complete.conversationId).isEqualTo(started.conversationId)
    assertThat(complete.conversation).isEqualTo(AiConversation(id = started.conversationId, title = "Hello"))
    assertThat(complete.userMessageEdge.node.content).isEqualTo("Hello")
    assertThat(complete.assistantMessageEdge.node.content).isEqualTo(chatModel.reply)
    assertThat(testChats.fetchMessages(chat).map { it.role to it.content }).containsExactly(
      AiChatMessageRole.USER to "Hello",
      AiChatMessageRole.ASSISTANT to chatModel.reply,
    )
  }

  @Test
  fun `streams into an existing conversation with its history`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin, updatedAt = firstMoment)
    testChats.createMessage(chat, AiChatMessageRole.USER, "earlier question")
    testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "earlier answer")

    val events = collectStream(conversationId = chat.publicId(), message = "next question")

    assertThat(events.last()).isInstanceOf(AiMessageCompleteEvent::class.java)
    assertThat(chatModel.prompts.single().instructions.filter { it.messageType != MessageType.SYSTEM }.map { it.messageType to it.text }).containsExactly(
      MessageType.USER to "earlier question",
      MessageType.ASSISTANT to "earlier answer",
      MessageType.USER to "next question",
    )
    assertThat(testChats.fetchMessages(chat).map { it.content })
      .containsExactly("earlier question", "earlier answer", "next question", chatModel.reply)
    assertThat(testChats.findChat(chat.conversationId)!!.updatedAt).isAfter(firstMoment)
  }

  @Test
  fun `the stream tells an anonymous viewer to log in`() {
    val events = collectStream(conversationId = null, message = "Hello")

    assertThat(events).containsExactly(
      AiMessageErrorEvent(
        errorCode = ChatErrorCode.NOT_LOGGED_IN,
        userFacingErrorMessage = "You're not logged in. Please log in and try again.",
      )
    )
  }

  @Test
  fun `the stream reports a conversation the viewer cannot load as not found`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()

    val events = collectStream(conversationId = otherUsersChat.publicId(), message = "Hello")

    assertThat((events.single() as AiMessageErrorEvent).errorCode).isEqualTo(ChatErrorCode.CONVERSATION_NOT_FOUND)
    assertThat(testChats.fetchMessages(otherUsersChat)).isEmpty()
  }

  private fun collectStream(
    conversationId: String?,
    message: String,
    model: AiChatModelInput = sonnet,
  ): List<AiMessageStreamEvent> {
    return chatDataFetcher.sendMessageStream(conversationId, message, model)
      .collectList()
      .block()!!
  }

  @Test
  fun `a conversation's last used model is the model and effort of its newest reply`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createAssistantMessage(chat, "One", AiChatModel.CLAUDE_OPUS_5_6, effort = null)
    testChats.createAssistantMessage(chat, "Two", AiChatModel.GEMINI_4_NEON, effort = "low")

    val lastUsedModel = fetchLastUsedModel(chat) as Gemini4NeonMessageModel

    assertThat(lastUsedModel.thinkingLevel).isEqualTo(Gemini4NeonThinkingLevel.LOW)
  }

  @Test
  fun `a conversation whose newest reply used the model's default effort has a last used model with no effort`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createAssistantMessage(chat, "One", AiChatModel.GEMINI_4_NEON, effort = "low")
    testChats.createAssistantMessage(chat, "Two", AiChatModel.CLAUDE_OPUS_5_6, effort = null)

    val lastUsedModel = fetchLastUsedModel(chat) as ClaudeOpus5_6MessageModel

    assertThat(lastUsedModel.effort).isNull()
  }

  @Test
  fun `a conversation with no reply that records a model has no last used model`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    testChats.createMessage(chat, AiChatMessageRole.USER, "Hello")
    testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "Hi")

    assertThat(fetchLastUsedModel(chat)).isNull()
  }

  @Test
  fun `the stream's last event can load its conversation's last used model where the event is delivered`() {
    testUsers.logInAsAdmin()

    val lastUsedModels = chatDataFetcher.sendMessageStream(conversationId = null, message = "Hello", sonnet)
      .ofType(AiMessageCompleteEvent::class.java)
      .map { complete -> fetchLastUsedModel(complete.conversation)!! }
      .collectList()
      .block()!!

    assertThat(lastUsedModels.single()).isInstanceOf(ClaudeSonnet5_6MessageModel::class.java)
  }

  private fun fetchLastUsedModel(chat: AiChat): AiMessageModel? {
    return fetchLastUsedModel(AiConversation(id = chat.publicId(), title = chat.title))
  }

  private fun fetchLastUsedModel(conversation: AiConversation): AiMessageModel? {
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .source(conversation)
      .build()

    return chatDataFetcher.getAiConversationLastUsedModel(DgsDataFetchingEnvironment(environment, applicationContext))
  }

  private fun fetchMessages(
    chat: AiChat,
    first: Int? = null,
    after: String? = null,
    last: Int? = null,
    before: String? = null,
  ): AiMessageConnection {
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .source(AiConversation(id = chat.publicId(), title = chat.title))
      .build()
    return chatDataFetcher.getAiConversationMessages(
      dfe = DgsDataFetchingEnvironment(environment, applicationContext),
      first = first,
      after = after,
      last = last,
      before = before,
    )
  }

  private fun AiChat.publicId(): String {
    return conversationId.toString()
  }
}
