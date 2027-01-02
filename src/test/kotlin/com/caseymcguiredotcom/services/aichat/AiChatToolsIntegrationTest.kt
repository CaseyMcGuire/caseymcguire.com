package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ToolCallingFakeChatModel
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.library.DocumentService
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.ai.model.tool.ToolCallingChatOptions
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AiChatToolsIntegrationTest @Autowired constructor(
  private val sessionService: SessionService,
  private val entClient: EntClient,
  private val aiChatTools: AiChatTools,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
  private val testChats: TestChats,
  private val documentService: DocumentService,
  private val aiChatInstructions: AiChatInstructions,
) : AbstractIntegrationTest() {

  private val sonnet = AiChatModelChoice(AiChatModel.CLAUDE_SONNET_5_6, effort = null)

  @Test
  fun `offers the library's tools to the model, each with a description and the shape of its input`() {
    val admin = testUsers.logInAsAdmin()
    val asset = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    val chatModel = modelThatReads(asset)

    buildChatService(chatModel).sendMessageAndAwaitReply(conversationId = null, message = "What does it say?", sonnet)

    val offeredTools = (chatModel.prompts.first().options as ToolCallingChatOptions).toolCallbacks!!.map { it.toolDefinition }
    assertThat(offeredTools.map { it.name() }).containsExactly(
      "find_text_in_library_asset",
      "get_library_asset_table_of_contents",
      "list_library_assets",
      "read_library_asset",
      "search_library",
    )
    assertThat(offeredTools).allSatisfy { assertThat(it.description()).isNotBlank() }
    val readTool = offeredTools.single { it.name() == "read_library_asset" }
    assertThat(readTool.inputSchema()).contains("\"assetId\"", "\"fromPage\"", "\"toPage\"")
    assertThat(readTool.inputSchema()).contains("The document's id, from search_library or list_library_assets.")
  }

  @Test
  fun `gives the model what a tool returned, and saves only its final reply`() {
    val admin = testUsers.logInAsAdmin()
    val asset = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    testAssets.createChunk(asset, position = 0, pageNumber = 1, content = "Monopolies escape competition")
    val chatModel = modelThatReads(asset)

    val result = buildChatService(chatModel).sendMessageAndAwaitReply(conversationId = null, message = "What does it say?", sonnet)

    assertThat(chatModel.toolResults.single()).contains("Monopolies escape competition")
    assertThat(result.assistantMessage.content).isEqualTo(chatModel.reply)
    val chat = testChats.findChat(result.conversationId)!!
    assertThat(testChats.fetchMessages(chat).map { it.content }).containsExactly("What does it say?", chatModel.reply)
  }

  @Test
  fun `a streamed reply runs a tool as the viewer who sent the message`() {
    val admin = testUsers.logInAsAdmin()
    val asset = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    testAssets.createChunk(asset, position = 0, pageNumber = 1, content = "Monopolies escape competition")
    val chatModel = modelThatReads(asset)

    val events = runBlocking {
      buildChatService(chatModel).sendMessageStream(conversationId = null, message = "What does it say?", sonnet, documentAssetIds = emptyList()).toList()
    }

    assertThat(chatModel.toolResults.single()).contains("Monopolies escape competition")
    val complete = events.last() as ChatStreamEvent.Complete
    assertThat(complete.assistantMessage.content).isEqualTo(chatModel.reply)
  }

  @Test
  fun `tells the model when a tool call fails, so that it can still reply`() {
    testUsers.logInAsAdmin()
    val idOfNoAsset = globalIdCodec.encode(GqlAsset::class, Long.MAX_VALUE)
    val chatModel = ToolCallingFakeChatModel("read_library_asset", """{"assetId": "$idOfNoAsset"}""")

    val result = buildChatService(chatModel).sendMessageAndAwaitReply(conversationId = null, message = "What does it say?", sonnet)

    assertThat(chatModel.toolResults.single()).containsIgnoringCase("not found")
    assertThat(result.assistantMessage.content).isEqualTo(chatModel.reply)
  }

  private fun modelThatReads(asset: Asset): ToolCallingFakeChatModel {
    val assetId = globalIdCodec.encode(GqlAsset::class, asset.id)

    return ToolCallingFakeChatModel("read_library_asset", """{"assetId": "$assetId", "fromPage": 1}""")
  }

  private fun buildChatService(chatModel: ToolCallingFakeChatModel): AiChatService {
    return AiChatService(
      AiChatClients(mapOf(AiChatProvider.CLAUDE to chatModel)),
      aiChatTools,
      entClient,
      sessionService,
      documentService,
      aiChatInstructions,
    )
  }
}
