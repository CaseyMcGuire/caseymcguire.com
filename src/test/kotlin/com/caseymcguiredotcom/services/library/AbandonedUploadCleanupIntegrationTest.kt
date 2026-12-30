package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Duration
import java.time.Instant

class AbandonedUploadCleanupIntegrationTest @Autowired constructor(
  private val abandonedUploadCleanup: AbandonedUploadCleanup,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `an upload still pending after the time allowed is marked timed out`() {
    val startedTooLongAgo = Instant.now().minus(AbandonedUploadCleanup.TIME_ALLOWED_FOR_AN_UPLOAD).minus(Duration.ofMinutes(1))
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN), createdAt = startedTooLongAgo)

    abandonedUploadCleanup.failAbandonedUploads()

    val assetAfterCleanup = testAssets.findAsset(asset)
    assertThat(assetAfterCleanup?.status).isEqualTo(AssetStatus.FAILED)
    assertThat(assetAfterCleanup?.failureReason).isEqualTo(AssetFailureReason.TIMED_OUT)
  }

  @Test
  fun `a file that reached storage for an abandoned upload is deleted`() {
    val startedTooLongAgo = Instant.now().minus(AbandonedUploadCleanup.TIME_ALLOWED_FOR_AN_UPLOAD).minus(Duration.ofMinutes(1))
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN), createdAt = startedTooLongAgo)
    fakeObjectStorageService.store(asset.storageKey, StoredObject(sizeInBytes = 1234, contentType = "application/pdf"))

    abandonedUploadCleanup.failAbandonedUploads()

    assertThat(fakeObjectStorageService.holds(asset.storageKey)).isFalse()
  }

  @Test
  fun `an upload still within the time allowed stays pending`() {
    val startedRecently = Instant.now().minus(AbandonedUploadCleanup.TIME_ALLOWED_FOR_AN_UPLOAD).plus(Duration.ofMinutes(1))
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN), createdAt = startedRecently)

    abandonedUploadCleanup.failAbandonedUploads()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.PENDING)
  }
}
