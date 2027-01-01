package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.FailedProposeDocumentTableOfContents
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsInput
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulProposeDocumentTableOfContents
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.policies.TableOfContentsIsValid
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.caseymcguiredotcom.services.library.DocumentService
import com.caseymcguiredotcom.services.library.TableOfContentsProposer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.json.JsonMapper
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AiDocumentMetadataProposalDataFetcherIntegrationTest @Autowired constructor(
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
  fun `a proposal is returned as the JSON of its entries`() {
    val document = createIngestedDocument()

    val response = propose(document, reply = ONE_CHAPTER) as SuccessfulProposeDocumentTableOfContents

    assertThat(response.tableOfContents)
      .isEqualTo(jsonMapper.readTree("""[{"title": "Chapter 1", "pageNumber": 1, "children": []}]"""))
  }

  @Test
  fun `a reply that is refused is reported with its reason and a message`() {
    val document = createIngestedDocument()

    val response = propose(document, reply = "No idea.")

    assertThat(response).isEqualTo(
      FailedProposeDocumentTableOfContents(
        reason = ProposeDocumentTableOfContentsFailureReason.INVALID_PROPOSAL,
        userFacingErrorMessage = "Couldn't propose a table of contents. Try again.",
      )
    )
  }

  @Test
  fun `a document that is not ingested is reported with its reason`() {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.UPLOADED)

    val response = propose(document, reply = ONE_CHAPTER) as FailedProposeDocumentTableOfContents

    assertThat(response.reason).isEqualTo(ProposeDocumentTableOfContentsFailureReason.NOT_INGESTED)
  }

  @Test
  fun `an anonymous viewer is told to log in`() {
    val document = testAssets.createAssetWithStatus(testUsers.createUser(role = null), AssetStatus.INGESTED)

    val response = propose(document, reply = ONE_CHAPTER) as FailedProposeDocumentTableOfContents

    assertThat(response.reason).isEqualTo(ProposeDocumentTableOfContentsFailureReason.NOT_AUTHENTICATED)
  }

  @Test
  fun `an id that is not an asset's is reported as not found`() {
    testUsers.logInAsAdmin()

    val response = buildFetcher(reply = ONE_CHAPTER)
      .proposeDocumentTableOfContents(ProposeDocumentTableOfContentsInput(assetId = "not-an-id"))
      as FailedProposeDocumentTableOfContents

    assertThat(response.reason).isEqualTo(ProposeDocumentTableOfContentsFailureReason.ASSET_NOT_FOUND)
  }

  private fun createIngestedDocument(): Asset {
    val document = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    testAssets.createChunk(document, position = 0, pageNumber = 1, content = "Chapter 1")

    return document
  }

  private fun propose(document: Asset, reply: String): ProposeDocumentTableOfContentsResponse {
    val assetId = globalIdCodec.encode(GqlAsset::class, document.id)

    return buildFetcher(reply).proposeDocumentTableOfContents(ProposeDocumentTableOfContentsInput(assetId = assetId))
  }

  private fun buildFetcher(reply: String): AiDocumentMetadataProposalDataFetcher {
    val aiChatClients = AiChatClients(mapOf(AiChatProvider.CLAUDE to FakeChatModel(replyChunks = listOf(reply))))
    val proposer = TableOfContentsProposer(aiChatClients, documentService, sessionService, tableOfContentsIsValid, jsonMapper)

    return AiDocumentMetadataProposalDataFetcher(proposer, globalIdCodec, jsonMapper)
  }
}
