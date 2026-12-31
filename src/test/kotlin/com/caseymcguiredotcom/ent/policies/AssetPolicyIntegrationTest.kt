package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired

class AssetPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `an admin can load their own asset`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val loadedAsset = entClient.assets
      .findById(testUsers.viewerContextFor(admin), asset.id)
      .getOrThrow()

    assertThat(loadedAsset).isEqualTo(asset)
  }

  @Test
  fun `an admin can load another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val loadedAsset = entClient.assets
      .findById(testUsers.viewerContextFor(admin), asset.id)
      .getOrThrow()

    assertThat(loadedAsset).isEqualTo(asset)
  }

  @Test
  fun `a user who is not an admin can load their own asset`() {
    val user = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(user)

    val loadedAsset = entClient.assets
      .findById(testUsers.viewerContextFor(user), asset.id)
      .getOrThrow()

    assertThat(loadedAsset).isEqualTo(asset)
  }

  @Test
  fun `a user who is not an admin cannot load another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    val user = testUsers.createUser(role = null)

    val result = entClient.assets.findById(testUsers.viewerContextFor(user), asset.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load an asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))

    val result = entClient.assets.findById(testUsers.anonymousViewerContext, asset.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an AI agent can load any user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))

    val loadedAsset = entClient.assets
      .findById(testUsers.aiAgentViewerContext, asset.id)
      .getOrThrow()

    assertThat(loadedAsset).isEqualTo(asset)
  }

  @Test
  fun `an AI agent cannot delete an asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))

    val result = entClient.assets.deleteById(testUsers.aiAgentViewerContext, asset.id)

    assertWriteDenied(result)
    assertThat(testAssets.findAsset(asset)).isNotNull()
  }

  @Test
  fun `an AI agent cannot create an asset`() {
    val owner = testUsers.createUser(role = Role.ADMIN)

    val result = saveAssetFor(owner, testUsers.aiAgentViewerContext)

    assertWriteDenied(result)
  }

  @Test
  fun `an admin can create an asset for themselves`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    saveAssetFor(admin, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testAssets.fetchAssetsOf(admin)).hasSize(1)
  }

  @Test
  fun `an admin cannot create an asset for another user`() {
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = saveAssetFor(otherUser, testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(testAssets.fetchAssetsOf(otherUser)).isEmpty()
  }

  @Test
  fun `a user who is not an admin cannot create an asset`() {
    val user = testUsers.createUser(role = null)

    val result = saveAssetFor(user, testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testAssets.fetchAssetsOf(user)).isEmpty()
  }

  @Test
  fun `an asset with a blank display name is rejected`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = saveAssetFor(admin, testUsers.viewerContextFor(admin), displayName = " ")

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `changing an asset's display name to a blank one is rejected`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val result = changeDisplayName(asset, " ", testUsers.viewerContextFor(admin))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `changing an asset's display name to one over 255 characters is rejected`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val result = changeDisplayName(asset, "a".repeat(256), testUsers.viewerContextFor(admin))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `an owner can change their asset's display name`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    changeDisplayName(asset, "Renamed", testUsers.viewerContextFor(owner)).getOrThrow()

    assertThat(testAssets.findAsset(asset)?.displayName).isEqualTo("Renamed")
  }

  @Test
  fun `a user cannot change the display name of another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    val otherUser = testUsers.createUser(role = null)

    val result = changeDisplayName(asset, "Renamed", testUsers.viewerContextFor(otherUser))

    assertWriteDenied(result)
    assertThat(testAssets.findAsset(asset)?.displayName).isEqualTo("report.pdf")
  }

  @Test
  fun `an asset with a display name over 255 characters is rejected`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = saveAssetFor(admin, testUsers.viewerContextFor(admin), displayName = "a".repeat(256))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `a new asset that is not pending is rejected`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = saveAssetFor(admin, testUsers.viewerContextFor(admin), status = AssetStatus.UPLOADED)

    assertRejectedForField(result, "status")
  }

  @ParameterizedTest
  @CsvSource("UPLOADED", "FAILED")
  fun `an admin can move their own pending asset on`(nextStatus: AssetStatus) {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    changeStatus(asset, nextStatus, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(nextStatus)
  }

  @ParameterizedTest
  @CsvSource(
    "UPLOADED, INGESTING",
    "INGESTING, INGESTED",
    "INGESTING, INGESTION_FAILED",
    "INGESTING, UPLOADED",
    "INGESTION_FAILED, INGESTING",
    "INGESTED, INGESTING",
  )
  fun `an uploaded asset can move through ingestion`(currentStatus: AssetStatus, nextStatus: AssetStatus) {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createAssetWithStatus(admin, currentStatus)

    changeStatus(asset, nextStatus, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(nextStatus)
  }

  @ParameterizedTest
  @CsvSource(
    "UPLOADED, PENDING",
    "UPLOADED, FAILED",
    "UPLOADED, INGESTED",
    "FAILED, PENDING",
    "FAILED, UPLOADED",
    "FAILED, INGESTING",
    "INGESTED, UPLOADED",
    "INGESTED, INGESTION_FAILED",
    "INGESTION_FAILED, INGESTED",
    "INGESTION_FAILED, UPLOADED",
  )
  fun `an asset cannot skip or reverse a step`(currentStatus: AssetStatus, nextStatus: AssetStatus) {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createAssetWithStatus(admin, currentStatus)

    val result = changeStatus(asset, nextStatus, testUsers.viewerContextFor(admin))

    assertRejectedForField(result, "status")
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(currentStatus)
  }

  @Test
  fun `an asset cannot fail without a failure reason`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val result = entClient.assets
      .update(asset.id) {
        status = AssetStatus.FAILED
      }
      .save(testUsers.viewerContextFor(admin))

    assertRejectedForField(result, "failureReason")
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `an asset that has not failed cannot have a failure reason`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val result = entClient.assets
      .update(asset.id) {
        status = AssetStatus.UPLOADED
        failureReason = AssetFailureReason.NOT_A_PDF
      }
      .save(testUsers.viewerContextFor(admin))

    assertRejectedForField(result, "failureReason")
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `an admin can update another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))
    val admin = testUsers.createUser(role = Role.ADMIN)

    changeStatus(asset, AssetStatus.UPLOADED, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.UPLOADED)
  }

  @Test
  fun `a user who is not an admin can update their own asset`() {
    val user = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(user)

    changeStatus(asset, AssetStatus.UPLOADED, testUsers.viewerContextFor(user)).getOrThrow()

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.UPLOADED)
  }

  @Test
  fun `a user who is not an admin cannot update another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    val user = testUsers.createUser(role = null)

    val result = changeStatus(asset, AssetStatus.UPLOADED, testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.PENDING)
  }

  @Test
  fun `an admin can delete their own asset`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    entClient.assets.deleteById(testUsers.viewerContextFor(admin), asset.id).getOrThrow()

    assertThat(testAssets.findAsset(asset)).isNull()
  }

  @Test
  fun `an admin can delete another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))
    val admin = testUsers.createUser(role = Role.ADMIN)

    entClient.assets.deleteById(testUsers.viewerContextFor(admin), asset.id).getOrThrow()

    assertThat(testAssets.findAsset(asset)).isNull()
  }

  @Test
  fun `a user who is not an admin can delete their own asset`() {
    val user = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(user)

    entClient.assets.deleteById(testUsers.viewerContextFor(user), asset.id).getOrThrow()

    assertThat(testAssets.findAsset(asset)).isNull()
  }

  @Test
  fun `a user who is not an admin cannot delete another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    val user = testUsers.createUser(role = null)

    val result = entClient.assets.deleteById(testUsers.viewerContextFor(user), asset.id)

    assertWriteDenied(result)
    assertThat(testAssets.findAsset(asset)).isNotNull()
  }

  private fun saveAssetFor(
    owner: User,
    viewerContext: ViewerContext<AppViewer>,
    displayName: String = "report.pdf",
    status: AssetStatus = AssetStatus.PENDING,
  ): MutationResult<*> {
    return entClient.assets
      .create(
        fileName = "report.pdf",
        displayName = displayName,
        storageBucket = "test-bucket",
        storageKey = "assets/${owner.id}/report.pdf",
        status = status,
        userId = owner.id,
      )
      .save(viewerContext)
  }

  private fun changeDisplayName(
    asset: Asset,
    displayName: String,
    viewerContext: ViewerContext<AppViewer>,
  ): MutationResult<*> {
    return entClient.assets
      .update(asset.id) {
        this.displayName = displayName
      }
      .save(viewerContext)
  }

  private fun changeStatus(
    asset: Asset,
    status: AssetStatus,
    viewerContext: ViewerContext<AppViewer>,
  ): MutationResult<*> {
    return entClient.assets
      .update(asset.id) {
        this.status = status
        failureReason = if (status == AssetStatus.FAILED) AssetFailureReason.FILE_MISSING else null
      }
      .save(viewerContext)
  }
}
