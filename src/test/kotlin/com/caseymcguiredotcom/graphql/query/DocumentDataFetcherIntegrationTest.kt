package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.AssetFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.AssetFileType
import com.caseymcguiredotcom.codegen.graphql.types.DocumentNotFoundResponse
import com.caseymcguiredotcom.codegen.graphql.types.AssetStatus
import com.caseymcguiredotcom.codegen.graphql.types.ConfirmDocumentUploadFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.ConfirmDocumentUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.DeleteDocumentInput
import com.caseymcguiredotcom.codegen.graphql.types.DeleteDocumentFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.FailedConfirmDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.FailedDeleteDocument
import com.caseymcguiredotcom.codegen.graphql.types.FailedStartDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.StartDocumentUploadFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.StartDocumentUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDocumentResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulConfirmDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteDocument
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulStartDocumentUpload
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.library.DocumentService
import com.caseymcguiredotcom.services.library.StoredObject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.node.JsonNodeFactory
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset
import com.caseymcguiredotcom.codegen.graphql.types.Document as GqlDocument

class DocumentDataFetcherIntegrationTest @Autowired constructor(
  private val documentDataFetcher: DocumentDataFetcher,
  private val documentService: DocumentService,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
) : AbstractIntegrationTest() {

  @AfterEach
  fun restoreStorage() {
    fakeObjectStorageService.isConfigured = true
  }

  @Test
  fun `startDocumentUpload returns the upload URL and the pending asset`() {
    testUsers.logInAsAdmin()

    val response = documentDataFetcher.startDocumentUpload(StartDocumentUploadInput(fileName = "report.pdf")) as SuccessfulStartDocumentUpload

    val asset = response.documentEdge.node
    assertThat(response.uploadUrl).startsWith("https://storage.test/${FakeObjectStorageService.BUCKET}/assets/")
    assertThat(asset.displayName).isEqualTo("report.pdf")
    assertThat(asset.status).isEqualTo(AssetStatus.PENDING)
    assertThat(asset.fileType).isNull()
    assertThat(asset.sizeInBytes).isNull()
    assertThat(asset.formattedSize).isNull()
    assertThat(documentDataFetcher.findDocument(asset.id)).isEqualTo(SuccessfulDocumentResponse(document = asset))
  }

  @Test
  fun `startDocumentUpload fails for a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = documentDataFetcher.startDocumentUpload(StartDocumentUploadInput(fileName = "report.pdf")) as FailedStartDocumentUpload

    assertThat(response.reason).isEqualTo(StartDocumentUploadFailureReason.PERMISSION_DENIED)
  }

  @Test
  fun `startDocumentUpload fails for an anonymous viewer`() {
    val response = documentDataFetcher.startDocumentUpload(StartDocumentUploadInput(fileName = "report.pdf")) as FailedStartDocumentUpload

    assertThat(response.reason).isEqualTo(StartDocumentUploadFailureReason.NOT_AUTHENTICATED)
  }

  @Test
  fun `startDocumentUpload fails when storage is not set up`() {
    testUsers.logInAsAdmin()
    fakeObjectStorageService.isConfigured = false

    val response = documentDataFetcher.startDocumentUpload(StartDocumentUploadInput(fileName = "report.pdf")) as FailedStartDocumentUpload

    assertThat(response.reason).isEqualTo(StartDocumentUploadFailureReason.STORAGE_NOT_CONFIGURED)
  }

  @Test
  fun `startDocumentUpload fails with the rule's message for a blank file name`() {
    testUsers.logInAsAdmin()

    val response = documentDataFetcher.startDocumentUpload(StartDocumentUploadInput(fileName = " ")) as FailedStartDocumentUpload

    assertThat(response).isEqualTo(
      FailedStartDocumentUpload(
        reason = StartDocumentUploadFailureReason.INVALID_FILE_NAME,
        userFacingErrorMessage = "A document needs a display name",
      )
    )
  }

  @Test
  fun `confirmDocumentUpload returns the uploaded asset with its size and type`() {
    testUsers.logInAsAdmin()
    val pendingUpload = documentService.startUpload("report.pdf")
    fakeObjectStorageService.store(
      pendingUpload.asset.storageKey,
      StoredObject(sizeInBytes = 1234, contentType = "application/pdf"),
    )
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = documentDataFetcher.confirmDocumentUpload(ConfirmDocumentUploadInput(assetId = assetId)) as SuccessfulConfirmDocumentUpload

    assertThat(response.document).isEqualTo(
      GqlDocument(
        id = assetId,
        displayName = "report.pdf",
        fileName = "report.pdf",
        fileType = AssetFileType.PDF,
        sizeInBytes = 1234.0,
        formattedSize = "1.2 KB",
        status = AssetStatus.UPLOADED,
        createdAt = pendingUpload.asset.createdAt.toString(),
        tableOfContents = JsonNodeFactory.instance.arrayNode(),
      )
    )
  }

  @Test
  fun `an uploaded asset's size is formatted in bytes, kilobytes or megabytes`() {
    testUsers.logInAsAdmin()

    assertThat(confirmUploadOfSize(1023).formattedSize).isEqualTo("1023 B")
    assertThat(confirmUploadOfSize(1536).formattedSize).isEqualTo("1.5 KB")
    assertThat(confirmUploadOfSize(1024 * 1024).formattedSize).isEqualTo("1.0 MB")
  }

  @Test
  fun `confirmDocumentUpload rejects the upload when its file is not in storage`() {
    testUsers.logInAsAdmin()
    val pendingUpload = documentService.startUpload("report.pdf")
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = documentDataFetcher.confirmDocumentUpload(ConfirmDocumentUploadInput(assetId = assetId)) as FailedConfirmDocumentUpload

    assertThat(response.reason).isEqualTo(ConfirmDocumentUploadFailureReason.FILE_MISSING)
    assertThat(response.userFacingErrorMessage)
      .isEqualTo("report.pdf could not be uploaded: the file did not reach storage.")
    assertThat(response.failedDocument?.status).isEqualTo(AssetStatus.FAILED)
    assertThat(response.failedDocument?.failureReason).isEqualTo(AssetFailureReason.FILE_MISSING)
  }

  @Test
  fun `confirmDocumentUpload gives the same rejection when called again`() {
    testUsers.logInAsAdmin()
    val pendingUpload = documentService.startUpload("photo.png")
    fakeObjectStorageService.store(
      pendingUpload.asset.storageKey,
      StoredObject(sizeInBytes = 1234, contentType = "image/png"),
    )
    val input = ConfirmDocumentUploadInput(assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id))
    val firstResponse = documentDataFetcher.confirmDocumentUpload(input) as FailedConfirmDocumentUpload

    val secondResponse = documentDataFetcher.confirmDocumentUpload(input)

    assertThat(firstResponse.reason).isEqualTo(ConfirmDocumentUploadFailureReason.NOT_A_PDF)
    assertThat(secondResponse).isEqualTo(firstResponse)
  }

  @Test
  fun `confirmDocumentUpload fails for an id that is not an asset's`() {
    testUsers.logInAsAdmin()

    val response = documentDataFetcher.confirmDocumentUpload(ConfirmDocumentUploadInput(assetId = "not-an-asset-id")) as FailedConfirmDocumentUpload

    assertThat(response.reason).isEqualTo(ConfirmDocumentUploadFailureReason.ASSET_NOT_FOUND)
    assertThat(response.failedDocument).isNull()
  }

  @Test
  fun `documents pages through the current user's documents, newest first`() {
    testUsers.logInAsAdmin()
    val olderAsset = documentService.startUpload("older.pdf").asset
    val newerAsset = documentService.startUpload("newer.pdf").asset

    val firstPage = documentDataFetcher.fetchDocuments(first = 1, after = null)
    val secondPage = documentDataFetcher.fetchDocuments(first = 1, after = firstPage.pageInfo.endCursor)

    assertThat(firstPage.edges.map { it.node.id })
      .containsExactly(globalIdCodec.encode(GqlAsset::class, newerAsset.id))
    assertThat(firstPage.pageInfo.hasNextPage).isTrue()
    assertThat(secondPage.edges.map { it.node.id })
      .containsExactly(globalIdCodec.encode(GqlAsset::class, olderAsset.id))
    assertThat(secondPage.pageInfo.hasNextPage).isFalse()
  }

  @Test
  fun `document reports an id that is not an asset's as not found`() {
    testUsers.logInAsAdmin()

    assertThat(documentDataFetcher.findDocument("not-an-asset-id")).isInstanceOf(DocumentNotFoundResponse::class.java)
  }

  @Test
  fun `deleteDocument returns the deleted asset's id and the asset is gone`() {
    testUsers.logInAsAdmin()
    val pendingUpload = documentService.startUpload("report.pdf")
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = documentDataFetcher.deleteDocument(DeleteDocumentInput(assetId = assetId)) as SuccessfulDeleteDocument

    assertThat(response.deletedAssetId).isEqualTo(assetId)
    assertThat(documentDataFetcher.findDocument(assetId)).isInstanceOf(DocumentNotFoundResponse::class.java)
  }

  @Test
  fun `deleteDocument fails for an asset that does not exist`() {
    testUsers.logInAsAdmin()

    val response = documentDataFetcher.deleteDocument(DeleteDocumentInput(assetId = globalIdCodec.encode(GqlAsset::class, -1L))) as FailedDeleteDocument

    assertThat(response.reason).isEqualTo(DeleteDocumentFailureReason.ASSET_NOT_FOUND)
  }

  private fun confirmUploadOfSize(sizeInBytes: Long): GqlAsset {
    val pendingUpload = documentService.startUpload("report.pdf")
    fakeObjectStorageService.store(
      pendingUpload.asset.storageKey,
      StoredObject(sizeInBytes = sizeInBytes, contentType = "application/pdf"),
    )
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = documentDataFetcher.confirmDocumentUpload(ConfirmDocumentUploadInput(assetId = assetId))

    return (response as SuccessfulConfirmDocumentUpload).document
  }
}
