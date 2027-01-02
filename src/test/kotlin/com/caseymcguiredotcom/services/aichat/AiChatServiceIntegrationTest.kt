package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.library.DocumentService
import entkt.runtime.result.EntMutationPrivacyDeniedException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import com.anthropic.models.messages.ThinkingConfigAdaptive
import org.springframework.ai.anthropic.AnthropicChatOptions
import org.springframework.ai.chat.messages.MessageType
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.ai.google.genai.GoogleGenAiChatOptions
import org.springframework.ai.google.genai.common.GoogleGenAiThinkingLevel
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.util.UUID
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AiChatServiceIntegrationTest @Autowired constructor(
  private val sessionService: SessionService,
  private val entClient: EntClient,
  private val aiChatTools: AiChatTools,
  private val testUsers: TestUsers,
  private val testChats: TestChats,
  private val documentService: DocumentService,
  private val aiChatInstructions: AiChatInstructions,
  private val testAssets: TestAssets,
  private val globalIdCodec: GlobalIdCodec,
) : AbstractIntegrationTest() {

  private val chatModel = FakeChatModel(defaultOptions = AnthropicChatOptions.builder().build())
  private val geminiModel = FakeChatModel(listOf("from Gemini"), GoogleGenAiChatOptions.builder().build())
  private val aiChatService = AiChatService(
    AiChatClients(
      mapOf(
        AiChatProvider.CLAUDE to chatModel,
        AiChatProvider.GEMINI to geminiModel,
      )
    ),
    aiChatTools,
    entClient,
    sessionService,
    documentService,
    aiChatInstructions,
  )

  private val sonnet = AiChatModelChoice(AiChatModel.CLAUDE_SONNET_5_6, effort = null)

  private fun buildChatService(provider: AiChatProvider, chatModel: FakeChatModel): AiChatService {
    return AiChatService(AiChatClients(mapOf(provider to chatModel)), aiChatTools, entClient, sessionService, documentService, aiChatInstructions)
  }

  private val firstMoment = Instant.parse("2026-01-01T00:00:00Z")

  @Test
  fun `starts a conversation titled with the first message and saves both messages`() {
    val admin = testUsers.logInAsAdmin()

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    val chat = testChats.findChat(result.conversationId)!!
    assertThat(chat.userId).isEqualTo(admin.id)
    assertThat(chat.title).isEqualTo("Hello")
    assertThat(result.userMessage.role).isEqualTo(AiChatMessageRole.USER)
    assertThat(result.userMessage.content).isEqualTo("Hello")
    assertThat(result.assistantMessage.role).isEqualTo(AiChatMessageRole.ASSISTANT)
    assertThat(result.assistantMessage.content).isEqualTo(chatModel.reply)
    assertThat(testChats.fetchMessages(chat)).containsExactly(result.userMessage, result.assistantMessage)
  }

  @Test
  fun `tells the model about the library ahead of the chat, without saving that as a message`() {
    testUsers.logInAsAdmin()

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    val firstInstruction = chatModel.prompts.single().instructions.first()
    assertThat(firstInstruction.messageType).isEqualTo(MessageType.SYSTEM)
    assertThat(firstInstruction.text).contains("library", "name the document and cite the page", "[[cite:assetId:pageNumber]]")
    val chat = testChats.findChat(result.conversationId)!!
    assertThat(testChats.fetchMessages(chat).map { it.role }).containsExactly(AiChatMessageRole.USER, AiChatMessageRole.ASSISTANT)
  }

  @Test
  fun `tells the model which documents a chat answers from, with the ids the library tools take`() {
    val admin = testUsers.logInAsAdmin()
    val firstBook = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    val secondBook = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)

    aiChatService.sendMessageAndAwaitReply(
      conversationId = null,
      message = "Hello",
      modelChoice = sonnet,
      documentAssetIds = listOf(firstBook.id, secondBook.id),
    )

    assertThat(readInstructions(chatModel.prompts.single())).contains(
      "- \"${testAssets.fetchDisplayNameOf(firstBook)}\" (assetId: ${globalIdCodec.encode(GqlAsset::class, firstBook.id)})",
      "- \"${testAssets.fetchDisplayNameOf(secondBook)}\" (assetId: ${globalIdCodec.encode(GqlAsset::class, secondBook.id)})",
      "Answer from these documents",
      "such as [[cite:${globalIdCodec.encode(GqlAsset::class, firstBook.id)}:12]]",
    )
  }

  @Test
  fun `keeps telling the model about a chat's documents on later messages`() {
    val admin = testUsers.logInAsAdmin()
    val book = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    val started = aiChatService.sendMessageAndAwaitReply(
      conversationId = null,
      message = "Hello",
      modelChoice = sonnet,
      documentAssetIds = listOf(book.id),
    )

    aiChatService.sendMessageAndAwaitReply(started.conversationId.toString(), message = "And then?", sonnet)

    assertThat(readInstructions(chatModel.prompts.last())).contains(globalIdCodec.encode(GqlAsset::class, book.id))
  }

  @Test
  fun `does not name any document to the model in a chat that has none`() {
    testUsers.logInAsAdmin()

    aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    assertThat(readInstructions(chatModel.prompts.single())).doesNotContain("(assetId:", "Answer from these documents", "such as [[cite:")
  }

  private fun readInstructions(prompt: Prompt): String {
    return prompt.instructions.first { it.messageType == MessageType.SYSTEM }.text!!
  }

  @Test
  fun `saves no thinking when the model gave none`() {
    testUsers.logInAsAdmin()

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    assertThat(result.assistantMessage.thinkingSummary).isNull()
  }

  @Test
  fun `a stream gives the model's thinking ahead of its reply, and saves it apart from the reply`() {
    testUsers.logInAsAdmin()
    val thinkingModel = FakeChatModel(
      replyChunks = listOf("The", " answer"),
      defaultOptions = AnthropicChatOptions.builder().build(),
      thinkingChunks = listOf("Weighing", " it up"),
    )

    val events = runBlocking {
      buildChatService(AiChatProvider.CLAUDE, thinkingModel)
        .sendMessageStream(conversationId = null, message = "Hello", sonnet, documentAssetIds = emptyList())
        .toList()
    }

    val thinkingAndReply = events.filter { it is ChatStreamEvent.ThinkingChunk || it is ChatStreamEvent.Chunk }
    assertThat(thinkingAndReply).containsExactly(
      ChatStreamEvent.ThinkingChunk(events.first().conversationId, "Weighing"),
      ChatStreamEvent.ThinkingChunk(events.first().conversationId, " it up"),
      ChatStreamEvent.Chunk(events.first().conversationId, "The"),
      ChatStreamEvent.Chunk(events.first().conversationId, " answer"),
    )
    val complete = events.last() as ChatStreamEvent.Complete
    assertThat(complete.assistantMessage.content).isEqualTo("The answer")
    assertThat(complete.assistantMessage.thinkingSummary).isEqualTo("Weighing it up")
  }

  @Test
  fun `asks Claude for a summary of its thinking`() {
    testUsers.logInAsAdmin()

    aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    val options = chatModel.prompts.single().options as AnthropicChatOptions
    assertThat(options.thinking!!.asAdaptive().display()).hasValue(ThinkingConfigAdaptive.Display.SUMMARIZED)
  }

  @Test
  fun `asks Gemini to include its thoughts`() {
    testUsers.logInAsAdmin()
    val helium = AiChatModelChoice(AiChatModel.GEMINI_HELIUM, effort = null)

    aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", helium)

    val options = geminiModel.prompts.single().options as GoogleGenAiChatOptions
    assertThat(options.includeThoughts).isTrue()
  }

  @Test
  fun `asks ChatGPT for a summary of its reasoning`() {
    testUsers.logInAsAdmin()
    val chatGptModel = FakeChatModel(defaultOptions = OpenAiResponsesChatOptions.builder().build())
    val sol = AiChatModelChoice(AiChatModel.GPT_6_2_SOL, effort = null)

    buildChatService(AiChatProvider.CHATGPT, chatGptModel).sendMessageAndAwaitReply(conversationId = null, message = "Hello", sol)

    val options = chatGptModel.prompts.single().options as OpenAiResponsesChatOptions
    assertThat(options.reasoningSummary).isEqualTo("auto")
  }

  @Test
  fun `cuts the title to the first 80 characters of the first message`() {
    testUsers.logInAsAdmin()
    val longMessage = "a".repeat(81)

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = longMessage, sonnet)

    val chat = testChats.findChat(result.conversationId)!!
    assertThat(chat.title).isEqualTo("a".repeat(80))
    assertThat(result.userMessage.content).isEqualTo(longMessage)
  }

  @Test
  fun `continues a conversation and replays its history to the model`() {
    testUsers.logInAsAdmin()
    val conversationId = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "first", sonnet).conversationId

    val result = aiChatService.sendMessageAndAwaitReply(conversationId.toString(), message = "second", sonnet)

    assertThat(result.conversationId).isEqualTo(conversationId)
    assertThat(chatModel.prompts.last().instructions.filter { it.messageType != MessageType.SYSTEM }.map { it.messageType to it.text }).containsExactly(
      MessageType.USER to "first",
      MessageType.ASSISTANT to chatModel.reply,
      MessageType.USER to "second",
    )
    val chat = testChats.findChat(conversationId)!!
    assertThat(testChats.fetchMessages(chat).map { it.content })
      .containsExactly("first", chatModel.reply, "second", chatModel.reply)
  }

  @Test
  fun `gives Claude room for a long reply`() {
    testUsers.logInAsAdmin()

    aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    assertThat(chatModel.prompts.single().options?.maxTokens).isEqualTo(20_000)
  }

  @Test
  fun `asks the chosen model's provider for that model at that effort`() {
    testUsers.logInAsAdmin()
    val carbonAtHigh = AiChatModelChoice(AiChatModel.GEMINI_4_CARBON, effort = "high")

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", carbonAtHigh)

    val options = geminiModel.prompts.single().options as GoogleGenAiChatOptions
    assertThat(options.model).isEqualTo("gemini-4-carbon")
    assertThat(options.thinkingLevel).isEqualTo(GoogleGenAiThinkingLevel.HIGH)
    assertThat(result.assistantMessage.content).isEqualTo("from Gemini")
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `sends no effort when the model's default is wanted`() {
    testUsers.logInAsAdmin()

    aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet)

    val options = chatModel.prompts.single().options as AnthropicChatOptions
    assertThat(options.model).isEqualTo("claude-sonnet-5-6")
    assertThat(options.outputConfig).isNull()
  }

  @Test
  fun `records the model and effort on the assistant message only`() {
    testUsers.logInAsAdmin()
    val fableAtMax = AiChatModelChoice(AiChatModel.CLAUDE_FABLE_5_2, effort = "max")

    val result = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", fableAtMax)

    assertThat(result.assistantMessage.model).isEqualTo(AiChatModel.CLAUDE_FABLE_5_2)
    assertThat(result.assistantMessage.effort).isEqualTo("max")
    assertThat(result.userMessage.model).isNull()
    assertThat(result.userMessage.effort).isNull()
  }

  @Test
  fun `refuses a model whose provider is not set up and saves nothing`() {
    val admin = testUsers.logInAsAdmin()
    val astra = AiChatModelChoice(AiChatModel.GPT_6_3_ASTRA, effort = null)

    assertThatThrownBy { aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", astra) }
      .isInstanceOf(AiChatModelNotAvailableException::class.java)

    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `a streamed reply uses the chosen model and records it`() {
    testUsers.logInAsAdmin()
    val heliumAtMinimal = AiChatModelChoice(AiChatModel.GEMINI_HELIUM, effort = "minimal")

    val events = runBlocking {
      aiChatService.sendMessageStream(conversationId = null, message = "Hello", heliumAtMinimal, documentAssetIds = emptyList()).toList()
    }

    val options = geminiModel.prompts.single().options as GoogleGenAiChatOptions
    assertThat(options.model).isEqualTo("gemini-helium")
    assertThat(options.thinkingLevel).isEqualTo(GoogleGenAiThinkingLevel.MINIMAL)
    val complete = events.last() as ChatStreamEvent.Complete
    assertThat(complete.assistantMessage.model).isEqualTo(AiChatModel.GEMINI_HELIUM)
    assertThat(complete.assistantMessage.effort).isEqualTo("minimal")
    assertThat(complete.userMessage.model).isNull()
  }

  @Test
  fun `the newest message with a model follows the newest reply`() {
    testUsers.logInAsAdmin()
    val opus = AiChatModelChoice(AiChatModel.CLAUDE_OPUS_5_6, effort = null)
    val conversationId = aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "first", sonnet).conversationId

    aiChatService.sendMessageAndAwaitReply(conversationId.toString(), message = "second", opus)

    val newestMessageWithModel = aiChatService.findNewestMessageWithModel(conversationId)

    assertThat(newestMessageWithModel?.model).isEqualTo(AiChatModel.CLAUDE_OPUS_5_6)
  }

  @Test
  fun `refuses to find the newest message with a model in another user's conversation`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()

    assertThatThrownBy { aiChatService.findNewestMessageWithModel(otherUsersChat.conversationId) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `a new message moves the chat's updated-at forward`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin, updatedAt = firstMoment)

    aiChatService.sendMessageAndAwaitReply(conversationId = chat.conversationId.toString(), message = "Hello", sonnet)

    assertThat(testChats.findChat(chat.conversationId)!!.updatedAt).isAfter(firstMoment)
  }

  @Test
  fun `refuses to send into another user's conversation`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()

    assertThatThrownBy { aiChatService.sendMessageAndAwaitReply(otherUsersChat.conversationId.toString(), "Hello", sonnet) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(testChats.fetchMessages(otherUsersChat)).isEmpty()
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `refuses a conversation that does not exist`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { aiChatService.sendMessageAndAwaitReply(UUID.randomUUID().toString(), "Hello", sonnet) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot send a message`() {
    assertThatThrownBy { aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet) }
      .isInstanceOf(UserNotLoggedInException::class.java)
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `a user who is not an admin cannot start a conversation`() {
    val user = testUsers.createUser(role = null)
    testUsers.logInAs(user)

    assertThatThrownBy { aiChatService.sendMessageAndAwaitReply(conversationId = null, message = "Hello", sonnet) }
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThat(testChats.fetchChatsOf(user)).isEmpty()
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `a user who is not an admin cannot read their own conversation`() {
    val user = testUsers.createUser(role = null)
    val chat = testChats.createChat(user)
    testUsers.logInAs(user)

    assertThat(aiChatService.findByConversationId(chat.conversationId)).isNull()
  }

  @Test
  fun `lists the viewer's conversations most recently updated first`() {
    val admin = testUsers.logInAsAdmin()
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))

    val conversations = aiChatService.getConversationsForCurrentUser()

    assertThat(conversations).containsExactly(newestChat, middleChat, oldestChat)
  }

  @Test
  fun `lists conversations least recently updated first when asked`() {
    val admin = testUsers.logInAsAdmin()
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)

    val conversations = aiChatService.getConversationsForCurrentUser(pageDirection = PageDirection.ASC)

    assertThat(conversations).containsExactly(oldestChat, newestChat)
  }

  @Test
  fun `leaves out other users' conversations`() {
    testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.logInAsAdmin()
    val ownChat = testChats.createChat(admin)

    assertThat(aiChatService.getConversationsForCurrentUser()).containsExactly(ownChat)
  }

  @Test
  fun `returns no more conversations than the limit`() {
    val admin = testUsers.logInAsAdmin()
    testChats.createChat(admin, updatedAt = firstMoment)
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))

    assertThat(aiChatService.getConversationsForCurrentUser(limit = 1)).containsExactly(newestChat)
  }

  @Test
  fun `pages past a cursor in either direction`() {
    val admin = testUsers.logInAsAdmin()
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))

    val olderThanNewest = aiChatService.getConversationsForCurrentUser(
      cursor = positionOf(newestChat),
      pageDirection = PageDirection.DESC,
    )
    val newerThanOldest = aiChatService.getConversationsForCurrentUser(
      cursor = positionOf(oldestChat),
      pageDirection = PageDirection.ASC,
    )

    assertThat(olderThanNewest).containsExactly(middleChat, oldestChat)
    assertThat(newerThanOldest).containsExactly(middleChat, newestChat)
  }

  @Test
  fun `pages through chats updated at the same moment without skipping or repeating any`() {
    val admin = testUsers.logInAsAdmin()
    val chats = List(4) { testChats.createChat(admin, updatedAt = firstMoment) }

    val pagedConversationIds = pageThroughConversations(pageSize = 1)

    assertThat(pagedConversationIds).containsExactlyInAnyOrderElementsOf(chats.map { it.conversationId })
  }

  @Test
  fun `orders chats updated at the same moment by conversation id in the database's order`() {
    val admin = testUsers.logInAsAdmin()
    val aboveBoundaryChat = testChats.createChat(admin, firstMoment, conversationIdStartingWith('8'))
    val lowestChat = testChats.createChat(admin, firstMoment, conversationIdStartingWith('0'))
    val highestChat = testChats.createChat(admin, firstMoment, conversationIdStartingWith('f'))
    val belowBoundaryChat = testChats.createChat(admin, firstMoment, conversationIdStartingWith('7'))

    val highestFirst = aiChatService.getConversationsForCurrentUser()
    val belowTheBoundaryChat = aiChatService.getConversationsForCurrentUser(
      cursor = positionOf(aboveBoundaryChat),
      pageDirection = PageDirection.DESC,
    )
    val aboveTheBoundaryChat = aiChatService.getConversationsForCurrentUser(
      cursor = positionOf(belowBoundaryChat),
      pageDirection = PageDirection.ASC,
    )

    assertThat(highestFirst).containsExactly(highestChat, aboveBoundaryChat, belowBoundaryChat, lowestChat)
    assertThat(belowTheBoundaryChat).containsExactly(belowBoundaryChat, lowestChat)
    assertThat(aboveTheBoundaryChat).containsExactly(aboveBoundaryChat, highestChat)
  }

  @Test
  fun `keeps its place when the cursor's chat is updated after the page was returned`() {
    val admin = testUsers.logInAsAdmin()
    val newestChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))
    val middleChat = testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(1))
    val oldestChat = testChats.createChat(admin, updatedAt = firstMoment)
    val firstPage = aiChatService.getConversationsForCurrentUser(limit = 2)
    val endOfFirstPage = positionOf(firstPage.last())

    aiChatService.sendMessageAndAwaitReply(conversationId = middleChat.conversationId.toString(), message = "Hello", sonnet)
    val secondPage = aiChatService.getConversationsForCurrentUser(cursor = endOfFirstPage, limit = 2)

    assertThat(firstPage).containsExactly(newestChat, middleChat)
    assertThat(secondPage).containsExactly(oldestChat)
  }

  @Test
  fun `a cursor taken from another user's chat only moves the boundary within the viewer's own chats`() {
    val otherUsersChat = testChats.createChat(
      owner = testUsers.createUser(role = Role.ADMIN),
      updatedAt = firstMoment.plusSeconds(1),
    )
    val admin = testUsers.logInAsAdmin()
    testChats.createChat(admin, updatedAt = firstMoment.plusSeconds(2))
    val olderChat = testChats.createChat(admin, updatedAt = firstMoment)

    val conversations = aiChatService.getConversationsForCurrentUser(cursor = positionOf(otherUsersChat))

    assertThat(conversations).containsExactly(olderChat)
  }

  @Test
  fun `an anonymous viewer cannot list conversations`() {
    assertThatThrownBy { aiChatService.getConversationsForCurrentUser() }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `a user who is not an admin and has no conversations gets an empty list`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(aiChatService.getConversationsForCurrentUser()).isEmpty()
  }

  @Test
  fun `lists a conversation's messages oldest first`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val firstMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "first")
    val secondMessage = testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "second")

    val messages = aiChatService.getMessagesForConversation(chat.conversationId)

    assertThat(messages).containsExactly(firstMessage, secondMessage)
  }

  @Test
  fun `pages messages after and before a cursor`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val firstMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "first")
    val secondMessage = testChats.createMessage(chat, AiChatMessageRole.ASSISTANT, "second")
    val thirdMessage = testChats.createMessage(chat, AiChatMessageRole.USER, "third")

    val afterFirst = aiChatService.getMessagesForConversation(
      conversationId = chat.conversationId,
      cursorMessageId = firstMessage.id,
      limit = 1,
    )
    val beforeThird = aiChatService.getMessagesForConversation(
      conversationId = chat.conversationId,
      cursorMessageId = thirdMessage.id,
      descending = true,
    )

    assertThat(afterFirst).containsExactly(secondMessage)
    assertThat(beforeThird).containsExactly(secondMessage, firstMessage)
  }

  @Test
  fun `leaves out the messages of the viewer's other conversations`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val message = testChats.createMessage(chat, AiChatMessageRole.USER, "in this chat")
    testChats.createMessage(testChats.createChat(admin), AiChatMessageRole.USER, "in another chat")

    assertThat(aiChatService.getMessagesForConversation(chat.conversationId)).containsExactly(message)
  }

  @Test
  fun `refuses to list the messages of another user's conversation`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    testChats.createMessage(otherUsersChat, AiChatMessageRole.USER, "private")
    testUsers.logInAsAdmin()

    assertThatThrownBy { aiChatService.getMessagesForConversation(otherUsersChat.conversationId) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `finds the viewer's conversation by its id`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)

    assertThat(aiChatService.findByConversationId(chat.conversationId)).isEqualTo(chat)
  }

  @Test
  fun `a conversation the viewer cannot load looks like one that does not exist`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))

    assertThat(aiChatService.findByConversationId(otherUsersChat.conversationId)).isNull()
    assertThat(aiChatService.findByConversationId(UUID.randomUUID())).isNull()

    testUsers.logInAsAdmin()

    assertThat(aiChatService.findByConversationId(otherUsersChat.conversationId)).isNull()
    assertThat(aiChatService.findByConversationId(UUID.randomUUID())).isNull()
  }

  private fun conversationIdStartingWith(firstHexDigit: Char): UUID {
    return UUID.fromString(firstHexDigit + UUID.randomUUID().toString().drop(1))
  }

  private fun pageThroughConversations(pageSize: Int): List<UUID> {
    val conversationIds = mutableListOf<UUID>()
    var cursor: ChatListPosition? = null
    repeat(10) {
      val page = aiChatService.getConversationsForCurrentUser(cursor = cursor, limit = pageSize)
      if (page.isEmpty()) {
        return conversationIds
      }
      conversationIds.addAll(page.map { it.conversationId })
      cursor = positionOf(page.last())
    }
    error("Paging did not reach the end")
  }

  private fun positionOf(chat: AiChat): ChatListPosition {
    return ChatListPosition(
      updatedAt = chat.updatedAt,
      conversationId = chat.conversationId,
    )
  }
}
