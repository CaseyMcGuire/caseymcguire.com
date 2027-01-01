package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class DocumentServiceIntegrationTest @Autowired constructor(
  private val documentService: DocumentService,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @AfterEach
  fun restoreStorage() {
    fakeObjectStorageService.isConfigured = true
  }

  @Test
  fun `starting an upload returns a pending asset and its upload URL`() {
    val admin = testUsers.logInAsAdmin()

    val pendingUpload = documentService.startUpload("report.pdf")

    val asset = pendingUpload.asset
    assertThat(asset.getLoadedMetadata().displayName).isEqualTo("report.pdf")
    assertThat(asset.status).isEqualTo(AssetStatus.PENDING)
    assertThat(asset.userId).isEqualTo(admin.id)
    assertThat(asset.storageBucket).isEqualTo(FakeObjectStorageService.BUCKET)
    assertThat(asset.storageKey).startsWith("assets/${admin.id}/").endsWith("/report.pdf")
    assertThat(pendingUpload.uploadUrl)
      .isEqualTo("https://storage.test/${FakeObjectStorageService.BUCKET}/${asset.storageKey}")
  }

  @Test
  fun `starting an upload creates the asset's document metadata`() {
    testUsers.logInAsAdmin()

    val asset = documentService.startUpload("report.pdf").asset

    assertThat(testAssets.findMetadataOf(asset)).isNotNull()
  }

  @Test
  fun `the storage key replaces unsafe characters while the display name keeps them`() {
    testUsers.logInAsAdmin()

    val asset = documentService.startUpload("my report (final).pdf").asset

    assertThat(asset.getLoadedMetadata().displayName).isEqualTo("my report (final).pdf")
    assertThat(asset.storageKey).endsWith("/my_report__final_.pdf")
  }

  @Test
  fun `two uploads of the same file name get different storage keys`() {
    testUsers.logInAsAdmin()

    val firstAsset = documentService.startUpload("report.pdf").asset
    val secondAsset = documentService.startUpload("report.pdf").asset

    assertThat(firstAsset.storageKey).isNotEqualTo(secondAsset.storageKey)
  }

  @Test
  fun `a user who is not an admin cannot start an upload`() {
    val user = testUsers.createUser(role = null)
    testUsers.logInAs(user)

    assertThatThrownBy { documentService.startUpload("report.pdf") }
      .isInstanceOf(PermissionDeniedException::class.java)
    assertThat(testAssets.fetchAssetsOf(user)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot start an upload`() {
    assertThatThrownBy { documentService.startUpload("report.pdf") }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `starting an upload fails and creates nothing when storage is not set up`() {
    val admin = testUsers.logInAsAdmin()
    fakeObjectStorageService.isConfigured = false

    assertThatThrownBy { documentService.startUpload("report.pdf") }
      .isInstanceOf(ObjectStorageNotConfiguredException::class.java)
    assertThat(testAssets.fetchAssetsOf(admin)).isEmpty()
  }

  @Test
  fun `starting an upload with a blank file name is rejected`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { documentService.startUpload(" ") }
      .isInstanceOf(InvalidInputException::class.java)
  }

  @Test
  fun `confirming an upload of a stored PDF returns the uploaded document with its metadata`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    val document = documentService.confirmUpload(pendingAsset.id)

    assertThat(document.status).isEqualTo(AssetStatus.UPLOADED)
    assertThat(document.getLoadedMetadata().displayName).isEqualTo("report.pdf")
  }

  @Test
  fun `confirming an upload of a file that is not a PDF marks the asset failed`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("photo.png").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "image/png"))

    val document = documentService.confirmUpload(pendingAsset.id)

    assertThat(document.status).isEqualTo(AssetStatus.FAILED)
    assertThat(document.failureReason).isEqualTo(AssetFailureReason.NOT_A_PDF)
  }

  @Test
  fun `confirming an upload of an asset without document metadata fails`() {
    val assetWithoutMetadata = testAssets.createPendingAssetWithoutDocument(testUsers.logInAsAdmin())

    assertThatThrownBy { documentService.confirmUpload(assetWithoutMetadata.id) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(testAssets.findAsset(assetWithoutMetadata)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `an asset without document metadata is not found as a document`() {
    val assetWithoutMetadata = testAssets.createPendingAssetWithoutDocument(testUsers.logInAsAdmin())

    assertThat(documentService.findDocument(assetWithoutMetadata.id)).isNull()
  }

  @Test
  fun `the current user's documents are listed newest first, without other users' documents`() {
    testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()
    val olderAsset = documentService.startUpload("older.pdf").asset
    val newerAsset = documentService.startUpload("newer.pdf").asset

    val assets = documentService.fetchDocumentsOfCurrentUser(afterAssetId = null, limit = 10)

    assertThat(assets).containsExactly(newerAsset, olderAsset)
  }

  @Test
  fun `an asset without document metadata is not listed`() {
    val admin = testUsers.logInAsAdmin()
    val document = documentService.startUpload("report.pdf").asset
    val assetWithoutMetadata = testAssets.createPendingAssetWithoutDocument(admin)

    val assets = documentService.fetchDocumentsOfCurrentUser(afterAssetId = null, limit = 10)

    assertThat(assets.map { it.id }).contains(document.id).doesNotContain(assetWithoutMetadata.id)
  }

  @Test
  fun `listing after a document returns only older documents, up to the limit`() {
    testUsers.logInAsAdmin()
    val oldestAsset = documentService.startUpload("oldest.pdf").asset
    val middleAsset = documentService.startUpload("middle.pdf").asset
    val newestAsset = documentService.startUpload("newest.pdf").asset

    val assets = documentService.fetchDocumentsOfCurrentUser(afterAssetId = newestAsset.id, limit = 1)

    assertThat(assets).containsExactly(middleAsset)
    assertThat(assets).doesNotContain(oldestAsset)
  }

  @Test
  fun `deleting a document removes its asset and its metadata`() {
    testUsers.logInAsAdmin()
    val document = documentService.startUpload("report.pdf").asset

    documentService.deleteDocument(document.id)

    assertThat(testAssets.findAsset(document)).isNull()
    assertThat(testAssets.findMetadataOf(document)).isNull()
  }

  @Test
  fun `deleting an asset without document metadata as a document fails and keeps it`() {
    val assetWithoutMetadata = testAssets.createPendingAssetWithoutDocument(testUsers.logInAsAdmin())

    assertThatThrownBy { documentService.deleteDocument(assetWithoutMetadata.id) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(testAssets.findAsset(assetWithoutMetadata)).isNotNull()
  }
}
