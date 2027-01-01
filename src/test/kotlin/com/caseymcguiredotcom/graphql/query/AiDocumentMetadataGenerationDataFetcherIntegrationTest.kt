package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.FailedGenerateDocumentTableOfContents
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsInput
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulGenerateDocumentTableOfContents
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.policies.TableOfContentsIsValid
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.services.library.DocumentService
import com.caseymcguiredotcom.services.library.TableOfContentsGenerator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.json.JsonMapper
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AiDocumentMetadataGenerationDataFetcherIntegrationTest @Autowired constructor(
  private val documentService: DocumentService,
  private val sessionService: SessionService,
  private val tableOfContentsIsValid: TableOfContentsIsValid,
  private val jsonMapper: JsonMapper,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {
  companion object {
    private const val ONE_CHAPTER = """{"entries": [{"title": "Chapter 1", "pageNumber": 1, "level": 0}]}"""
  }

  @Test
  fun `a generated table of contents is returned as the JSON of its entries`() {
    val document = createIngestedDocument()

    val response = generate(document, reply = ONE_CHAPTER) as SuccessfulGenerateDocumentTableOfContents

    assertThat(response.tableOfContents)
      .isEqualTo(jsonMapper.readTree("""[{"title": "Chapter 1", "pageNumber": 1, "children": []}]"""))
  }

  @Test
  fun `a reply that is refused is reported with its reason and a message`() {
    val document = createIngestedDocument()

    val response = generate(document, reply = "No idea.")

    assertThat(response).isEqualTo(
      FailedGenerateDocumentTableOfContents(
        reason = GenerateDocumentTableOfContentsFailureReason.INVALID_RESULT,
        userFacingErrorMessage = "Couldn't generate a table of contents. Try again.",
      )
    )
  }

  @Test
  fun `a document that is not ingested is reported with its reason`() {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.UPLOADED)

    val response = generate(document, reply = ONE_CHAPTER) as FailedGenerateDocumentTableOfContents

    assertThat(response.reason).isEqualTo(GenerateDocumentTableOfContentsFailureReason.NOT_INGESTED)
  }

  @Test
  fun `an anonymous viewer is told to log in`() {
    val document = testAssets.createAssetWithStatus(testUsers.createUser(role = null), AssetStatus.INGESTED)

    val response = generate(document, reply = ONE_CHAPTER) as FailedGenerateDocumentTableOfContents

    assertThat(response.reason).isEqualTo(GenerateDocumentTableOfContentsFailureReason.NOT_AUTHENTICATED)
  }

  @Test
  fun `an id that is not an asset's is reported as not found`() {
    testUsers.logInAsAdmin()

    val response = buildFetcher(reply = ONE_CHAPTER)
      .generateDocumentTableOfContents(GenerateDocumentTableOfContentsInput(assetId = "not-an-id"))
      as FailedGenerateDocumentTableOfContents

    assertThat(response.reason).isEqualTo(GenerateDocumentTableOfContentsFailureReason.ASSET_NOT_FOUND)
  }

  private fun createIngestedDocument(): Asset {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    testAssets.createChunk(document, position = 0, pageNumber = 1, content = "Chapter 1")

    return document
  }

  private fun generate(document: Asset, reply: String): GenerateDocumentTableOfContentsResponse {
    val assetId = globalIdCodec.encode(GqlAsset::class, document.id)

    return buildFetcher(reply).generateDocumentTableOfContents(GenerateDocumentTableOfContentsInput(assetId = assetId))
  }

  private fun buildFetcher(reply: String): AiDocumentMetadataGenerationDataFetcher {
    val aiChatClients = AiChatClients(mapOf(AiChatProvider.CLAUDE to FakeChatModel(replyChunks = listOf(reply))))
    val generator = TableOfContentsGenerator(aiChatClients, documentService, sessionService, tableOfContentsIsValid, jsonMapper)

    return AiDocumentMetadataGenerationDataFetcher(generator, globalIdCodec, jsonMapper)
  }
}
