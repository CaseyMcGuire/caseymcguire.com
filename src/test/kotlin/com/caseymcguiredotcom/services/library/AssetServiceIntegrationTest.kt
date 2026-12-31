package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeAssetIngestionQueue
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetFileType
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

class AssetServiceIntegrationTest @Autowired constructor(
  private val assetService: AssetService,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val fakeAssetIngestionQueue: FakeAssetIngestionQueue,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @AfterEach
  fun restoreStorage() {
    fakeObjectStorageService.isConfigured = true
  }

  @Test
  fun `creating a pending upload returns a pending asset and its upload URL`() {
    val admin = testUsers.logInAsAdmin()

    val pendingUpload = assetService.createPendingUpload("report.pdf")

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
  fun `creating a pending upload creates the asset's document metadata`() {
    testUsers.logInAsAdmin()

    val asset = assetService.createPendingUpload("report.pdf").asset

    assertThat(testAssets.findMetadataOf(asset)).isNotNull()
  }

  @Test
  fun `the storage key replaces unsafe characters while the display name keeps them`() {
    testUsers.logInAsAdmin()

    val asset = assetService.createPendingUpload("my report (final).pdf").asset

    assertThat(asset.getLoadedMetadata().displayName).isEqualTo("my report (final).pdf")
    assertThat(asset.storageKey).endsWith("/my_report__final_.pdf")
  }

  @Test
  fun `two uploads of the same file name get different storage keys`() {
    testUsers.logInAsAdmin()

    val firstAsset = assetService.createPendingUpload("report.pdf").asset
    val secondAsset = assetService.createPendingUpload("report.pdf").asset

    assertThat(firstAsset.storageKey).isNotEqualTo(secondAsset.storageKey)
  }

  @Test
  fun `a user who is not an admin cannot create a pending upload`() {
    val user = testUsers.createUser(role = null)
    testUsers.logInAs(user)

    assertThatThrownBy { assetService.createPendingUpload("report.pdf") }
      .isInstanceOf(PermissionDeniedException::class.java)
    assertThat(testAssets.fetchAssetsOf(user)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot create a pending upload`() {
    assertThatThrownBy { assetService.createPendingUpload("report.pdf") }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `creating a pending upload fails and creates nothing when storage is not set up`() {
    val admin = testUsers.logInAsAdmin()
    fakeObjectStorageService.isConfigured = false

    assertThatThrownBy { assetService.createPendingUpload("report.pdf") }
      .isInstanceOf(ObjectStorageNotConfiguredException::class.java)
    assertThat(testAssets.fetchAssetsOf(admin)).isEmpty()
  }

  @Test
  fun `creating a pending upload with a blank file name is rejected`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { assetService.createPendingUpload(" ") }
      .isInstanceOf(InvalidInputException::class.java)
  }

  @Test
  fun `confirming an upload of a stored PDF marks the asset uploaded with its size and type`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    val asset = assetService.confirmUpload(pendingAsset.id)

    assertThat(asset.status).isEqualTo(AssetStatus.UPLOADED)
    assertThat(asset.sizeInBytes).isEqualTo(1234)
    assertThat(asset.fileType).isEqualTo(AssetFileType.PDF)
    assertThat(asset.failureReason).isNull()
  }

  @Test
  fun `confirming an upload of a stored PDF queues the asset for ingestion`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    assetService.confirmUpload(pendingAsset.id)

    assertThat(fakeAssetIngestionQueue.addedAssetIds).contains(pendingAsset.id)
  }

  @Test
  fun `confirming an upload that fails does not queue the asset for ingestion`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset

    assetService.confirmUpload(pendingAsset.id)

    assertThat(fakeAssetIngestionQueue.addedAssetIds).doesNotContain(pendingAsset.id)
  }

  @Test
  fun `confirming an upload whose file is not in storage marks the asset failed`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset

    val asset = assetService.confirmUpload(pendingAsset.id)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.FILE_MISSING)
    assertThat(asset.sizeInBytes).isNull()
    assertThat(asset.fileType).isNull()
  }

  @Test
  fun `confirming an upload of a file that is not a PDF marks the asset failed and deletes the file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("photo.png").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "image/png"))

    val asset = assetService.confirmUpload(pendingAsset.id)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.NOT_A_PDF)
    assertThat(fakeObjectStorageService.holds(pendingAsset.storageKey)).isFalse()
  }

  @Test
  fun `confirming an upload of a file over the size limit marks the asset failed and deletes the file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("huge.pdf").asset
    fakeObjectStorageService.store(
      pendingAsset.storageKey,
      StoredObject(sizeInBytes = AssetService.MAX_FILE_SIZE_IN_BYTES + 1, contentType = "application/pdf"),
    )

    val asset = assetService.confirmUpload(pendingAsset.id)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.TOO_LARGE)
    assertThat(fakeObjectStorageService.holds(pendingAsset.storageKey)).isFalse()
  }

  @Test
  fun `a file exactly at the size limit is accepted`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("large.pdf").asset
    fakeObjectStorageService.store(
      pendingAsset.storageKey,
      StoredObject(sizeInBytes = AssetService.MAX_FILE_SIZE_IN_BYTES, contentType = "application/pdf"),
    )

    val asset = assetService.confirmUpload(pendingAsset.id)

    assertThat(asset.status).isEqualTo(AssetStatus.UPLOADED)
  }

  @Test
  fun `confirming an upload a second time returns the asset unchanged`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))
    val uploadedAsset = assetService.confirmUpload(pendingAsset.id)

    val assetAfterSecondCall = assetService.confirmUpload(pendingAsset.id)

    assertThat(assetAfterSecondCall).isEqualTo(uploadedAsset)
  }

  @Test
  fun `confirming an upload of an asset that does not exist fails`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { assetService.confirmUpload(-1) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `a user who is not an admin cannot confirm another user's upload`() {
    val pendingAsset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThatThrownBy { assetService.confirmUpload(pendingAsset.id) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(testAssets.findAsset(pendingAsset)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `the current user's assets are listed newest first, without other users' assets`() {
    testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAsAdmin()
    val olderAsset = assetService.createPendingUpload("older.pdf").asset
    val newerAsset = assetService.createPendingUpload("newer.pdf").asset

    val assets = assetService.fetchAssetsOfCurrentUser(afterAssetId = null, limit = 10)

    assertThat(assets).containsExactly(newerAsset, olderAsset)
  }

  @Test
  fun `an asset without document metadata is not listed`() {
    val admin = testUsers.logInAsAdmin()
    val document = assetService.createPendingUpload("report.pdf").asset
    val assetWithoutMetadata = testAssets.createPendingAssetWithoutDocument(admin)

    val assets = assetService.fetchAssetsOfCurrentUser(afterAssetId = null, limit = 10)

    assertThat(assets.map { it.id }).contains(document.id).doesNotContain(assetWithoutMetadata.id)
  }

  @Test
  fun `listing after an asset returns only older assets, up to the limit`() {
    testUsers.logInAsAdmin()
    val oldestAsset = assetService.createPendingUpload("oldest.pdf").asset
    val middleAsset = assetService.createPendingUpload("middle.pdf").asset
    val newestAsset = assetService.createPendingUpload("newest.pdf").asset

    val assets = assetService.fetchAssetsOfCurrentUser(afterAssetId = newestAsset.id, limit = 1)

    assertThat(assets).containsExactly(middleAsset)
    assertThat(assets).doesNotContain(oldestAsset)
  }

  @Test
  fun `deleting an asset removes it and its stored file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = assetService.createPendingUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    assetService.deleteAsset(pendingAsset.id)

    assertThat(testAssets.findAsset(pendingAsset)).isNull()
    assertThat(fakeObjectStorageService.holds(pendingAsset.storageKey)).isFalse()
  }

  @Test
  fun `deleting an asset that is being ingested is refused and keeps its file`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTING)
    fakeObjectStorageService.store(asset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    assertThatThrownBy { assetService.deleteAsset(asset.id) }
      .isInstanceOf(AssetBeingIngestedException::class.java)

    assertThat(testAssets.findAsset(asset)).isNotNull()
    assertThat(fakeObjectStorageService.holds(asset.storageKey)).isTrue()
  }

  @Test
  fun `deleting an asset that does not exist fails`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { assetService.deleteAsset(-1) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }
}
