package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.policies.TableOfContentsIsValid
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.ai.anthropic.AnthropicChatOptions
import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.ai.chat.messages.MessageType
import org.springframework.ai.chat.metadata.ChatGenerationMetadata
import org.springframework.ai.chat.metadata.FinishReasonCategory
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.model.Generation
import org.springframework.ai.chat.prompt.ChatOptions
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.json.JsonMapper

class TableOfContentsGeneratorIntegrationTest @Autowired constructor(
  private val documentService: DocumentService,
  private val sessionService: SessionService,
  private val tableOfContentsIsValid: TableOfContentsIsValid,
  private val jsonMapper: JsonMapper,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {
  companion object {
    private const val TWO_CHAPTERS = """
      {"entries": [
        {"title": "Part One", "pageNumber": 1, "level": 0},
        {"title": " Chapter 1 ", "pageNumber": 1, "level": 1},
        {"title": "Chapter 2", "pageNumber": 3, "level": 1}
      ]}
    """
  }

  @Test
  fun `a generated table of contents is the model's entries, nested by their levels, with titles trimmed`() {
    val document = createDocumentWithThreePages()
    val chatModel = FakeChatModel(replyChunks = listOf(TWO_CHAPTERS))

    val generation = buildGenerator(chatModel).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(
      TableOfContentsGeneration.Generated(
        listOf(
          TableOfContentsEntry(
            title = "Part One",
            pageNumber = 1,
            children = listOf(
              TableOfContentsEntry(title = "Chapter 1", pageNumber = 1, children = emptyList()),
              TableOfContentsEntry(title = "Chapter 2", pageNumber = 3, children = emptyList()),
            ),
          ),
        )
      )
    )
  }

  @Test
  fun `a generated table of contents is not saved`() {
    val document = createDocumentWithThreePages()

    buildGenerator(FakeChatModel(replyChunks = listOf(TWO_CHAPTERS))).generateTableOfContents(document.id)

    assertThat(testAssets.findMetadataOf(document)?.tableOfContents).isNull()
  }

  @Test
  fun `the model is sent the first words of the first passage of each page`() {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    val fiftyWords = (1..50).joinToString(" ") { "word$it" }
    testAssets.createChunk(document, position = 0, pageNumber = 1, content = "Chapter 1")
    testAssets.createChunk(document, position = 1, pageNumber = 2, content = fiftyWords)
    testAssets.createChunk(document, position = 2, pageNumber = 2, content = "later on page two")
    val chatModel = FakeChatModel(replyChunks = listOf(TWO_CHAPTERS))

    buildGenerator(chatModel).generateTableOfContents(document.id)

    val messages = chatModel.prompts.single().instructions
    val fortyWords = (1..40).joinToString(" ") { "word$it" }
    assertThat(messages.map { it.messageType }).containsExactly(MessageType.SYSTEM, MessageType.USER)
    assertThat(messages.last().text).isEqualTo("Page 1: Chapter 1\nPage 2: $fortyWords")
  }

  @Test
  fun `the model is sent a schema for its reply that requires every field and allows no others`() {
    val document = createDocumentWithThreePages()
    val chatModel = FakeChatModel(listOf(TWO_CHAPTERS), AnthropicChatOptions.builder().build())

    buildGenerator(chatModel).generateTableOfContents(document.id)

    val options = chatModel.prompts.single().options as AnthropicChatOptions
    val schema = jsonMapper.readTree(options.outputSchema)
    val entrySchema = schema.at("/properties/entries/items")
    assertThat(options.model).isEqualTo("claude-sonnet-5-6")
    assertThat(schema.at("/required").values().map { it.asString() }).containsExactly("entries")
    assertThat(schema.at("/additionalProperties").asBoolean()).isFalse()
    assertThat(entrySchema.at("/required").values().map { it.asString() }).containsExactlyInAnyOrder("title", "pageNumber", "level")
    assertThat(entrySchema.at("/additionalProperties").asBoolean()).isFalse()
    assertThat(entrySchema.at("/properties/pageNumber/type").asString()).isEqualTo("integer")
  }

  @ParameterizedTest
  @EnumSource(value = AssetStatus::class, names = ["INGESTED"], mode = EnumSource.Mode.EXCLUDE)
  fun `a document that is not ingested gets no table of contents, and the model is not asked`(status: AssetStatus) {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), status)
    val chatModel = FakeChatModel()

    val generation = buildGenerator(chatModel).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.NotIngested)
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `a document with no text gets no table of contents, and the model is not asked`() {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    val chatModel = FakeChatModel()

    val generation = buildGenerator(chatModel).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.NoReadableText)
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `nothing is generated when the server has no client for the model`() {
    val document = createDocumentWithThreePages()
    val generator = buildGenerator(AiChatClients(emptyMap()))

    assertThat(generator.generateTableOfContents(document.id)).isEqualTo(TableOfContentsGeneration.AiNotAvailable)
  }

  @Test
  fun `a request to the model that fails is reported as failed`() {
    val document = createDocumentWithThreePages()

    val generation = buildGenerator(FailingChatModel()).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.AiRequestFailed)
  }

  @Test
  fun `a reply that was cut off at the length limit is reported as too long`() {
    val document = createDocumentWithThreePages()

    val generation = buildGenerator(CutOffChatModel()).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.ReplyTooLong)
  }

  @Test
  fun `the model is given room for a long reply`() {
    val document = createDocumentWithThreePages()
    val chatModel = FakeChatModel(listOf(TWO_CHAPTERS), AnthropicChatOptions.builder().build())

    buildGenerator(chatModel).generateTableOfContents(document.id)

    assertThat(chatModel.prompts.single().options?.maxTokens).isEqualTo(20_000)
  }

  @Test
  fun `an empty reply means no headings were found`() {
    val document = createDocumentWithThreePages()

    val generation = buildGenerator(FakeChatModel(replyChunks = listOf("""{"entries": []}"""))).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.NoHeadingsFound)
  }

  @ParameterizedTest
  @ValueSource(
    strings = [
      "I could not find a table of contents.",
      """{"entries": [{"title": "Chapter 1", "pageNumber": 1}]}""",
      """{"entries": [{"title": "  ", "pageNumber": 1, "level": 0}]}""",
      """{"entries": [{"title": "Chapter 1", "pageNumber": 0, "level": 0}]}""",
      """{"entries": [{"title": "Chapter 1", "pageNumber": 4, "level": 0}]}""",
      """{"entries": [{"title": "Chapter 1", "pageNumber": 3, "level": 0}, {"title": "Chapter 2", "pageNumber": 2, "level": 0}]}""",
      """{"entries": [{"title": "Part One", "pageNumber": 2, "level": 0}, {"title": "Chapter 1", "pageNumber": 1, "level": 1}]}""",
      """{"entries": [{"title": "Chapter 1", "pageNumber": 1, "level": 1}]}""",
      """{"entries": [{"title": "Part One", "pageNumber": 1, "level": 0}, {"title": "Section 1", "pageNumber": 1, "level": 2}]}""",
      """{"entries": [{"title": "Part One", "pageNumber": 1, "level": 0}, {"title": "Chapter 1", "pageNumber": 1, "level": -1}]}""",
    ]
  )
  fun `a reply that is not a table of contents this document could have is refused whole`(reply: String) {
    val document = createDocumentWithThreePages()

    val generation = buildGenerator(FakeChatModel(replyChunks = listOf(reply))).generateTableOfContents(document.id)

    assertThat(generation).isEqualTo(TableOfContentsGeneration.InvalidResult)
  }

  @Test
  fun `an anonymous viewer cannot generate a table of contents`() {
    val document = createDocumentWithThreePages(owner = testUsers.createUser(role = null))
    val chatModel = FakeChatModel()

    assertThatThrownBy { buildGenerator(chatModel).generateTableOfContents(document.id) }
      .isInstanceOf(UserNotLoggedInException::class.java)
    assertThat(chatModel.prompts).isEmpty()
  }

  @Test
  fun `a user cannot generate a table of contents for someone else's document`() {
    val document = createDocumentWithThreePages(owner = testUsers.createUser(role = null))
    testUsers.logInAs(testUsers.createUser(role = null))
    val chatModel = FakeChatModel()

    assertThatThrownBy { buildGenerator(chatModel).generateTableOfContents(document.id) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(chatModel.prompts).isEmpty()
  }

  private fun createDocumentWithThreePages(owner: User = testUsers.logInAsAdmin()): Asset {
    val document = testAssets.createAssetWithStatus(owner, AssetStatus.INGESTED)

    for (pageNumber in 1..3) {
      testAssets.createChunk(document, position = pageNumber - 1, pageNumber = pageNumber, content = "Page $pageNumber text")
    }

    return document
  }

  private fun buildGenerator(chatModel: ChatModel): TableOfContentsGenerator {
    return buildGenerator(AiChatClients(mapOf(AiChatProvider.CLAUDE to chatModel)))
  }

  private fun buildGenerator(aiChatClients: AiChatClients): TableOfContentsGenerator {
    return TableOfContentsGenerator(aiChatClients, documentService, sessionService, tableOfContentsIsValid, jsonMapper)
  }

  private class CutOffChatModel : ChatModel {
    override fun getOptions(): ChatOptions {
      return ChatOptions.builder().build()
    }

    override fun call(prompt: Prompt): ChatResponse {
      val metadata = ChatGenerationMetadata.builder()
        .finishReason("max_tokens")
        .finishReasonCategory(FinishReasonCategory.TRUNCATED)
        .build()

      return ChatResponse(listOf(Generation(AssistantMessage("""{"entries": [{"title": "Chapter 1", "pageN"""), metadata)))
    }
  }

  private class FailingChatModel : ChatModel {
    override fun getOptions(): ChatOptions {
      return ChatOptions.builder().build()
    }

    override fun call(prompt: Prompt): ChatResponse {
      error("The model could not be reached")
    }
  }
}
