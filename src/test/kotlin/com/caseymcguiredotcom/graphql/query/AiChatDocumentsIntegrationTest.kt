package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelInput
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageCompleteEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageErrorEvent
import com.caseymcguiredotcom.codegen.graphql.types.AiMessageStreamEvent
import com.caseymcguiredotcom.codegen.graphql.types.ChatErrorCode
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Input
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.CursorService
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.services.aichat.AiChatInstructions
import com.caseymcguiredotcom.services.aichat.AiChatService
import com.caseymcguiredotcom.services.aichat.AiChatTools
import com.caseymcguiredotcom.services.library.DocumentService
import com.jayway.jsonpath.DocumentContext
import com.jayway.jsonpath.JsonPath
import com.netflix.graphql.dgs.DgsQueryExecutor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AiChatDocumentsIntegrationTest @Autowired constructor(
  private val queryExecutor: DgsQueryExecutor,
  private val sessionService: SessionService,
  private val cursorService: CursorService,
  private val entClient: EntClient,
  private val aiChatTools: AiChatTools,
  private val documentService: DocumentService,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testChats: TestChats,
  private val testAssets: TestAssets,
  private val aiChatInstructions: AiChatInstructions,
) : AbstractIntegrationTest() {

  private val chatDataFetcher = ChatDataFetcher(
    AiChatService(
      AiChatClients(mapOf(AiChatProvider.CLAUDE to FakeChatModel())),
      aiChatTools,
      entClient,
      sessionService,
      documentService,
      aiChatInstructions,
    ),
    cursorService,
    globalIdCodec,
  )

  private val sonnet = AiChatModelInput(claudeSonnet5_6 = ClaudeSonnet5_6Input())

  @Test
  fun `a chat started with documents answers from them, listed oldest upload first`() {
    val admin = testUsers.logInAsAdmin()
    val firstBook = createDocument(admin)
    val secondBook = createDocument(admin)

    val conversationId = startChat(documentIds = listOf(secondBook.publicId(), firstBook.publicId()))

    assertThat(fetchDocumentIdsOfConversation(conversationId))
      .containsExactly(firstBook.publicId(), secondBook.publicId())
  }

  @Test
  fun `a chat started without documents has none`() {
    testUsers.logInAsAdmin()

    val conversationId = startChat(documentIds = null)

    assertThat(fetchDocumentIdsOfConversation(conversationId)).isEmpty()
  }

  @Test
  fun `a document given twice is linked once`() {
    val admin = testUsers.logInAsAdmin()
    val book = createDocument(admin)

    val conversationId = startChat(documentIds = listOf(book.publicId(), book.publicId()))

    assertThat(fetchDocumentIdsOfConversation(conversationId)).containsExactly(book.publicId())
  }

  @Test
  fun `a document lists the viewer's chats that answer from it, most recently used first`() {
    val admin = testUsers.logInAsAdmin()
    val book = createDocument(admin)
    val olderChat = testChats.createChat(admin, updatedAt = Instant.parse("2026-01-01T00:00:00Z"))
    val newerChat = testChats.createChat(admin, updatedAt = Instant.parse("2026-01-02T00:00:00Z"))
    val chatAboutAnotherBook = testChats.createChat(admin)
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = null))
    testChats.addDocument(olderChat, book)
    testChats.addDocument(newerChat, book)
    testChats.addDocument(chatAboutAnotherBook, createDocument(admin))
    testChats.addDocument(otherUsersChat, book)

    assertThat(fetchConversationIdsOfDocument(book))
      .containsExactly(newerChat.conversationId.toString(), olderChat.conversationId.toString())
  }

  @Test
  fun `a document's chats are paged`() {
    val admin = testUsers.logInAsAdmin()
    val book = createDocument(admin)
    val olderChat = testChats.createChat(admin, updatedAt = Instant.parse("2026-01-01T00:00:00Z"))
    val newerChat = testChats.createChat(admin, updatedAt = Instant.parse("2026-01-02T00:00:00Z"))
    testChats.addDocument(olderChat, book)
    testChats.addDocument(newerChat, book)

    val firstPage = fetchConversationsOfDocument(book, arguments = "first: 1")
    val endCursor = firstPage.read<String>("pageInfo.endCursor")
    val secondPage = fetchConversationsOfDocument(book, arguments = "first: 1, after: \"$endCursor\"")

    assertThat(firstPage.read<List<String>>("edges[*].node.id")).containsExactly(newerChat.conversationId.toString())
    assertThat(firstPage.read<Boolean>("pageInfo.hasNextPage")).isTrue()
    assertThat(secondPage.read<List<String>>("edges[*].node.id")).containsExactly(olderChat.conversationId.toString())
    assertThat(secondPage.read<Boolean>("pageInfo.hasNextPage")).isFalse()
  }

  @Test
  fun `deleting a document keeps the chat, which then has no documents`() {
    val admin = testUsers.logInAsAdmin()
    val book = createDocument(admin)
    val conversationId = startChat(documentIds = listOf(book.publicId()))

    documentService.deleteDocument(book.id)

    assertThat(fetchDocumentIdsOfConversation(conversationId)).isEmpty()
  }

  @Test
  fun `a chat is not started when one of its documents does not exist`() {
    val admin = testUsers.logInAsAdmin()
    val book = createDocument(admin)
    val missingDocumentId = globalIdCodec.encode(GqlAsset::class, Long.MAX_VALUE)

    val events = sendMessage(conversationId = null, documentIds = listOf(book.publicId(), missingDocumentId))

    assertThat(readErrorCode(events)).isEqualTo(ChatErrorCode.DOCUMENT_NOT_FOUND)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `an asset that is not a document cannot be one of a chat's documents`() {
    val admin = testUsers.logInAsAdmin()
    val assetWithoutDocument = testAssets.createPendingAssetWithoutDocument(admin)

    val events = sendMessage(conversationId = null, documentIds = listOf(assetWithoutDocument.publicId()))

    assertThat(readErrorCode(events)).isEqualTo(ChatErrorCode.DOCUMENT_NOT_FOUND)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `an id that is not a document id is reported as a document that was not found`() {
    val admin = testUsers.logInAsAdmin()

    val events = sendMessage(conversationId = null, documentIds = listOf("not-a-document-id"))

    assertThat(readErrorCode(events)).isEqualTo(ChatErrorCode.DOCUMENT_NOT_FOUND)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `a chat cannot answer from more documents than the limit`() {
    val admin = testUsers.logInAsAdmin()
    val oneTooMany = (0..AiChatService.MAX_DOCUMENTS_IN_A_CHAT).map { createDocument(admin).publicId() }

    val events = sendMessage(conversationId = null, documentIds = oneTooMany)

    assertThat(readErrorCode(events)).isEqualTo(ChatErrorCode.TOO_MANY_DOCUMENTS)
    assertThat(testChats.fetchChatsOf(admin)).isEmpty()
  }

  @Test
  fun `a chat that has started cannot be given documents`() {
    val admin = testUsers.logInAsAdmin()
    val chat = testChats.createChat(admin)
    val book = createDocument(admin)

    val events = sendMessage(conversationId = chat.conversationId.toString(), documentIds = listOf(book.publicId()))

    assertThat(readErrorCode(events)).isEqualTo(ChatErrorCode.DOCUMENTS_CANNOT_CHANGE)
    assertThat(testChats.fetchMessages(chat)).isEmpty()
    assertThat(fetchDocumentIdsOfConversation(chat.conversationId.toString())).isEmpty()
  }

  private fun createDocument(owner: User): Asset {
    return testAssets.createAssetWithStatus(owner, AssetStatus.INGESTED)
  }

  private fun Asset.publicId(): String {
    return globalIdCodec.encode(GqlAsset::class, id)
  }

  private fun startChat(documentIds: List<String>?): String {
    val complete = sendMessage(conversationId = null, documentIds).last() as AiMessageCompleteEvent

    return complete.conversationId
  }

  private fun sendMessage(conversationId: String?, documentIds: List<String>?): List<AiMessageStreamEvent> {
    return chatDataFetcher.sendMessageStream(conversationId, message = "Hello", sonnet, documentIds)
      .collectList()
      .block()!!
  }

  private fun readErrorCode(events: List<AiMessageStreamEvent>): ChatErrorCode {
    return (events.single() as AiMessageErrorEvent).errorCode
  }

  private fun fetchDocumentIdsOfConversation(conversationId: String): List<String> {
    return queryExecutor.executeAndExtractJsonPath(
      """
      {
        aiConversation(id: "$conversationId") {
          documents {
            id
          }
        }
      }
      """.trimIndent(),
      "data.aiConversation.documents[*].id",
    )
  }

  private fun fetchConversationIdsOfDocument(document: Asset): List<String> {
    return fetchConversationsOfDocument(document, arguments = "first: 10").read("edges[*].node.id")
  }

  private fun fetchConversationsOfDocument(document: Asset, arguments: String): DocumentContext {
    val conversations: Map<String, Any?> = queryExecutor.executeAndExtractJsonPath(
      """
      {
        document(id: "${document.publicId()}") {
          ... on SuccessfulDocumentResponse {
            document {
              aiConversations($arguments) {
                edges {
                  node {
                    id
                  }
                }
                pageInfo {
                  hasNextPage
                  endCursor
                }
              }
            }
          }
        }
      }
      """.trimIndent(),
      "data.document.document.aiConversations",
    )

    return JsonPath.parse(conversations)
  }
}
