package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeAssetIngestionQueue
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class AssetIngestionRecoveryIntegrationTest @Autowired constructor(
  private val assetIngestionRecovery: AssetIngestionRecovery,
  private val fakeAssetIngestionQueue: FakeAssetIngestionQueue,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `the sweep queues an asset that is uploaded but not yet ingested`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.UPLOADED)

    assetIngestionRecovery.queueUploadedAssets()

    assertThat(fakeAssetIngestionQueue.addedAssetIds).contains(asset.id)
  }

  @ParameterizedTest
  @EnumSource(value = AssetStatus::class, names = ["UPLOADED"], mode = EnumSource.Mode.EXCLUDE)
  fun `the sweep does not queue an asset in any other status`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), status)

    assetIngestionRecovery.queueUploadedAssets()

    assertThat(fakeAssetIngestionQueue.addedAssetIds).doesNotContain(asset.id)
  }

  @Test
  fun `an ingesting asset that no worker holds goes back to uploaded`() {
    val asset = testAssets.createAssetWithStatus(createAdmin(), AssetStatus.INGESTING)

    assetIngestionRecovery.resetIngestionsWithoutAWorker()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.UPLOADED)
  }

  @Test
  fun `an ingesting asset that a worker holds is left to finish`() {
    val asset = testAssets.createAssetWithStatus(createAdmin(), AssetStatus.INGESTING)
    val rowIsLocked = CountDownLatch(1)
    val resetHasRun = CountDownLatch(1)
    val worker = Executors.newSingleThreadExecutor()

    val work = worker.submit {
      testAssets.holdRowLock(asset) {
        rowIsLocked.countDown()
        resetHasRun.await(30, TimeUnit.SECONDS)
      }
    }
    rowIsLocked.await(30, TimeUnit.SECONDS)

    assetIngestionRecovery.resetIngestionsWithoutAWorker()
    val statusWhileHeld = testAssets.findAsset(asset)?.status
    resetHasRun.countDown()
    work.get(30, TimeUnit.SECONDS)
    worker.shutdown()

    assertThat(statusWhileHeld).isEqualTo(AssetStatus.INGESTING)
  }

  @ParameterizedTest
  @EnumSource(value = AssetStatus::class, names = ["INGESTING"], mode = EnumSource.Mode.EXCLUDE)
  fun `the reset leaves an asset in any other status as it is`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(createAdmin(), status)

    assetIngestionRecovery.resetIngestionsWithoutAWorker()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(status)
  }

  private fun createAdmin(): User {
    return testUsers.createUser(role = Role.ADMIN)
  }
}
