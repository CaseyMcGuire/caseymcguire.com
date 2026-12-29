package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.AssetErrorCode
import com.caseymcguiredotcom.codegen.graphql.types.AssetFileType
import com.caseymcguiredotcom.codegen.graphql.types.AssetStatus
import com.caseymcguiredotcom.codegen.graphql.types.CompleteAssetUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.DeleteAssetInput
import com.caseymcguiredotcom.codegen.graphql.types.FailedAssetResponse
import com.caseymcguiredotcom.codegen.graphql.types.StartAssetUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCompleteAssetUpload
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteAsset
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulStartAssetUpload
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.library.AssetService
import com.caseymcguiredotcom.services.library.StoredObject
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AssetDataFetcherIntegrationTest @Autowired constructor(
  private val assetDataFetcher: AssetDataFetcher,
  private val assetService: AssetService,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
) : AbstractIntegrationTest() {

  @AfterEach
  fun restoreStorage() {
    fakeObjectStorageService.isConfigured = true
  }

  @Test
  fun `startAssetUpload returns the upload URL and the pending asset`() {
    testUsers.logInAsAdmin()

    val response = assetDataFetcher.startAssetUpload(StartAssetUploadInput(fileName = "report.pdf")) as SuccessfulStartAssetUpload

    val asset = response.assetEdge.node
    assertThat(response.uploadUrl).startsWith("https://storage.test/${FakeObjectStorageService.BUCKET}/assets/")
    assertThat(asset.displayName).isEqualTo("report.pdf")
    assertThat(asset.status).isEqualTo(AssetStatus.PENDING)
    assertThat(asset.fileType).isNull()
    assertThat(asset.sizeInBytes).isNull()
    assertThat(asset.formattedSize).isNull()
    assertThat(assetDataFetcher.findAsset(asset.id)).isEqualTo(asset)
  }

  @Test
  fun `startAssetUpload fails for a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = assetDataFetcher.startAssetUpload(StartAssetUploadInput(fileName = "report.pdf")) as FailedAssetResponse

    assertThat(response.errorCode).isEqualTo(AssetErrorCode.PERMISSION_DENIED)
  }

  @Test
  fun `startAssetUpload fails for an anonymous viewer`() {
    val response = assetDataFetcher.startAssetUpload(StartAssetUploadInput(fileName = "report.pdf")) as FailedAssetResponse

    assertThat(response.errorCode).isEqualTo(AssetErrorCode.NOT_AUTHENTICATED)
  }

  @Test
  fun `startAssetUpload fails when storage is not set up`() {
    testUsers.logInAsAdmin()
    fakeObjectStorageService.isConfigured = false

    val response = assetDataFetcher.startAssetUpload(StartAssetUploadInput(fileName = "report.pdf")) as FailedAssetResponse

    assertThat(response.errorCode).isEqualTo(AssetErrorCode.STORAGE_NOT_CONFIGURED)
  }

  @Test
  fun `startAssetUpload fails with the rule's message for a blank file name`() {
    testUsers.logInAsAdmin()

    val response = assetDataFetcher.startAssetUpload(StartAssetUploadInput(fileName = " ")) as FailedAssetResponse

    assertThat(response).isEqualTo(
      FailedAssetResponse(
        errorCode = AssetErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = "An asset needs a display name",
      )
    )
  }

  @Test
  fun `completeAssetUpload returns the uploaded asset with its size and type`() {
    testUsers.logInAsAdmin()
    val pendingUpload = assetService.createPendingUpload("report.pdf")
    fakeObjectStorageService.store(
      pendingUpload.asset.storageKey,
      StoredObject(sizeInBytes = 1234, contentType = "application/pdf"),
    )
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = assetDataFetcher.completeAssetUpload(CompleteAssetUploadInput(assetId = assetId)) as SuccessfulCompleteAssetUpload

    assertThat(response.asset).isEqualTo(
      GqlAsset(
        id = assetId,
        displayName = "report.pdf",
        fileType = AssetFileType.PDF,
        sizeInBytes = 1234.0,
        formattedSize = "1.2 KB",
        status = AssetStatus.UPLOADED,
        createdAt = pendingUpload.asset.createdAt.toString(),
      )
    )
  }

  @Test
  fun `an uploaded asset's size is formatted in bytes, kilobytes or megabytes`() {
    testUsers.logInAsAdmin()

    assertThat(completeUploadOfSize(1023).formattedSize).isEqualTo("1023 B")
    assertThat(completeUploadOfSize(1536).formattedSize).isEqualTo("1.5 KB")
    assertThat(completeUploadOfSize(1024 * 1024).formattedSize).isEqualTo("1.0 MB")
  }

  @Test
  fun `completeAssetUpload returns the asset as failed when its file is not in storage`() {
    testUsers.logInAsAdmin()
    val pendingUpload = assetService.createPendingUpload("report.pdf")
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = assetDataFetcher.completeAssetUpload(CompleteAssetUploadInput(assetId = assetId)) as SuccessfulCompleteAssetUpload

    assertThat(response.asset.status).isEqualTo(AssetStatus.FAILED)
  }

  @Test
  fun `completeAssetUpload fails for an id that is not an asset's`() {
    testUsers.logInAsAdmin()

    val response = assetDataFetcher.completeAssetUpload(CompleteAssetUploadInput(assetId = "not-an-asset-id")) as FailedAssetResponse

    assertThat(response.errorCode).isEqualTo(AssetErrorCode.ASSET_NOT_FOUND)
  }

  @Test
  fun `assets pages through the current user's assets, newest first`() {
    testUsers.logInAsAdmin()
    val olderAsset = assetService.createPendingUpload("older.pdf").asset
    val newerAsset = assetService.createPendingUpload("newer.pdf").asset

    val firstPage = assetDataFetcher.fetchAssets(first = 1, after = null)
    val secondPage = assetDataFetcher.fetchAssets(first = 1, after = firstPage.pageInfo.endCursor)

    assertThat(firstPage.edges.map { it.node.id })
      .containsExactly(globalIdCodec.encode(GqlAsset::class, newerAsset.id))
    assertThat(firstPage.pageInfo.hasNextPage).isTrue()
    assertThat(secondPage.edges.map { it.node.id })
      .containsExactly(globalIdCodec.encode(GqlAsset::class, olderAsset.id))
    assertThat(secondPage.pageInfo.hasNextPage).isFalse()
  }

  @Test
  fun `asset returns null for an id that is not an asset's`() {
    testUsers.logInAsAdmin()

    assertThat(assetDataFetcher.findAsset("not-an-asset-id")).isNull()
  }

  @Test
  fun `deleteAsset returns the deleted asset's id and the asset is gone`() {
    testUsers.logInAsAdmin()
    val pendingUpload = assetService.createPendingUpload("report.pdf")
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = assetDataFetcher.deleteAsset(DeleteAssetInput(assetId = assetId)) as SuccessfulDeleteAsset

    assertThat(response.deletedAssetId).isEqualTo(assetId)
    assertThat(assetDataFetcher.findAsset(assetId)).isNull()
  }

  @Test
  fun `deleteAsset fails for an asset that does not exist`() {
    testUsers.logInAsAdmin()

    val response = assetDataFetcher.deleteAsset(DeleteAssetInput(assetId = globalIdCodec.encode(GqlAsset::class, -1L))) as FailedAssetResponse

    assertThat(response.errorCode).isEqualTo(AssetErrorCode.ASSET_NOT_FOUND)
  }

  private fun completeUploadOfSize(sizeInBytes: Long): GqlAsset {
    val pendingUpload = assetService.createPendingUpload("report.pdf")
    fakeObjectStorageService.store(
      pendingUpload.asset.storageKey,
      StoredObject(sizeInBytes = sizeInBytes, contentType = "application/pdf"),
    )
    val assetId = globalIdCodec.encode(GqlAsset::class, pendingUpload.asset.id)

    val response = assetDataFetcher.completeAssetUpload(CompleteAssetUploadInput(assetId = assetId))

    return (response as SuccessfulCompleteAssetUpload).asset
  }
}
