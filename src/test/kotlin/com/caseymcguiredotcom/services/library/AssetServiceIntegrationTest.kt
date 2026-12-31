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
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class AssetServiceIntegrationTest @Autowired constructor(
  private val assetService: AssetService,
  private val documentService: DocumentService,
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
  fun `confirming an upload of a stored PDF marks the asset uploaded with its size and type`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    val asset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(asset.status).isEqualTo(AssetStatus.UPLOADED)
    assertThat(asset.sizeInBytes).isEqualTo(1234)
    assertThat(asset.fileType).isEqualTo(AssetFileType.PDF)
    assertThat(asset.failureReason).isNull()
  }

  @Test
  fun `confirming an upload of a stored PDF queues the asset for ingestion`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(fakeAssetIngestionQueue.addedAssetIds).contains(pendingAsset.id)
  }

  @Test
  fun `confirming an upload that fails does not queue the asset for ingestion`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset

    assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(fakeAssetIngestionQueue.addedAssetIds).doesNotContain(pendingAsset.id)
  }

  @Test
  fun `confirming an upload whose file is not in storage marks the asset failed`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset

    val asset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.FILE_MISSING)
    assertThat(asset.sizeInBytes).isNull()
    assertThat(asset.fileType).isNull()
  }

  @Test
  fun `confirming an upload of a file that is not a PDF marks the asset failed and deletes the file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("photo.png").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "image/png"))

    val asset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.NOT_A_PDF)
    assertThat(fakeObjectStorageService.holds(pendingAsset.storageKey)).isFalse()
  }

  @Test
  fun `confirming an upload of a file over the size limit marks the asset failed and deletes the file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("huge.pdf").asset
    fakeObjectStorageService.store(
      pendingAsset.storageKey,
      StoredObject(sizeInBytes = AssetService.MAX_FILE_SIZE_IN_BYTES + 1, contentType = "application/pdf"),
    )

    val asset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(asset.status).isEqualTo(AssetStatus.FAILED)
    assertThat(asset.failureReason).isEqualTo(AssetFailureReason.TOO_LARGE)
    assertThat(fakeObjectStorageService.holds(pendingAsset.storageKey)).isFalse()
  }

  @Test
  fun `a file exactly at the size limit is accepted`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("large.pdf").asset
    fakeObjectStorageService.store(
      pendingAsset.storageKey,
      StoredObject(sizeInBytes = AssetService.MAX_FILE_SIZE_IN_BYTES, contentType = "application/pdf"),
    )

    val asset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(asset.status).isEqualTo(AssetStatus.UPLOADED)
  }

  @Test
  fun `confirming an upload a second time returns the asset unchanged`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset
    fakeObjectStorageService.store(pendingAsset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))
    val uploadedAsset = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    val assetAfterSecondCall = assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF)

    assertThat(assetAfterSecondCall).isEqualTo(uploadedAsset)
  }

  @Test
  fun `confirming an upload of an asset that does not exist fails`() {
    testUsers.logInAsAdmin()

    assertThatThrownBy { assetService.confirmUpload(-1, AssetFileType.PDF) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `a user who is not an admin cannot confirm another user's upload`() {
    val pendingAsset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThatThrownBy { assetService.confirmUpload(pendingAsset.id, AssetFileType.PDF) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThat(testAssets.findAsset(pendingAsset)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `deleting an asset removes it and its stored file`() {
    testUsers.logInAsAdmin()
    val pendingAsset = documentService.startUpload("report.pdf").asset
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
