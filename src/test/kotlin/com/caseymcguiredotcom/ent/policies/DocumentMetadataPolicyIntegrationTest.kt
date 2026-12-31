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
import com.caseymcguiredotcom.ent.DocumentMetadata
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class DocumentMetadataPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `an asset's owner can load its metadata`() {
    val owner = testUsers.createUser(role = null)
    val metadata = metadataOf(testAssets.createPendingAsset(owner))

    val loadedMetadata = entClient.documentMetadata
      .findById(testUsers.viewerContextFor(owner), metadata.id)
      .getOrThrow()

    assertThat(loadedMetadata).isEqualTo(metadata)
  }

  @Test
  fun `an admin can load the metadata of another user's asset`() {
    val metadata = metadataOf(testAssets.createPendingAsset(testUsers.createUser(role = null)))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val loadedMetadata = entClient.documentMetadata
      .findById(testUsers.viewerContextFor(admin), metadata.id)
      .getOrThrow()

    assertThat(loadedMetadata).isEqualTo(metadata)
  }

  @Test
  fun `a user who is not an admin cannot load the metadata of another user's asset`() {
    val metadata = metadataOf(testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN)))
    val user = testUsers.createUser(role = null)

    val result = entClient.documentMetadata.findById(testUsers.viewerContextFor(user), metadata.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load document metadata`() {
    val metadata = metadataOf(testAssets.createPendingAsset(testUsers.createUser(role = null)))

    val result = entClient.documentMetadata.findById(testUsers.anonymousViewerContext, metadata.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an asset's owner can create its metadata`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAssetWithoutDocument(owner)

    val metadata = entClient.documentMetadata
      .create(
        displayName = "report.pdf",
        assetId = asset.id,
      )
      .saveAndLoad(testUsers.viewerContextFor(owner))
      .getOrThrow()

    assertThat(metadata.assetId).isEqualTo(asset.id)
  }

  @Test
  fun `a user who is not an admin cannot create metadata for another user's asset`() {
    val asset = testAssets.createPendingAssetWithoutDocument(testUsers.createUser(role = Role.ADMIN))
    val user = testUsers.createUser(role = null)

    val result = saveMetadataFor(asset, testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testAssets.findMetadataOf(asset)).isNull()
  }

  @Test
  fun `an asset cannot have metadata twice`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    assertThatThrownBy {
      saveMetadataFor(asset, testUsers.viewerContextFor(owner)).getOrThrow()
    }.hasStackTraceContaining("idx_document_metadata_asset_id_unique")
  }

  @Test
  fun `deleting an asset deletes its metadata`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    entClient.assets.deleteById(testUsers.viewerContextFor(owner), asset.id).getOrThrow()

    assertThat(testAssets.findMetadataOf(asset)).isNull()
  }

  @Test
  fun `nobody can delete metadata on its own, not even an admin`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)
    val metadata = metadataOf(asset)

    val result = entClient.documentMetadata.deleteById(testUsers.viewerContextFor(admin), metadata.id)

    assertWriteDenied(result)
    assertThat(testAssets.findMetadataOf(asset)).isNotNull()
  }

  @Test
  fun `metadata with a blank display name is rejected`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAssetWithoutDocument(owner)

    val result = saveMetadataFor(asset, testUsers.viewerContextFor(owner), displayName = " ")

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `metadata with a display name over 255 characters is rejected`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAssetWithoutDocument(owner)

    val result = saveMetadataFor(asset, testUsers.viewerContextFor(owner), displayName = "a".repeat(256))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `changing a display name to a blank one is rejected`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    val result = changeDisplayName(asset, " ", testUsers.viewerContextFor(owner))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `changing a display name to one over 255 characters is rejected`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    val result = changeDisplayName(asset, "a".repeat(256), testUsers.viewerContextFor(owner))

    assertRejectedForField(result, "displayName")
  }

  @Test
  fun `an owner can change their asset's display name`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    changeDisplayName(asset, "Renamed", testUsers.viewerContextFor(owner)).getOrThrow()

    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Renamed")
  }

  @Test
  fun `an admin can change the display name of another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))
    val admin = testUsers.createUser(role = Role.ADMIN)

    changeDisplayName(asset, "Renamed", testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Renamed")
  }

  @Test
  fun `a user cannot change the display name of another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    val otherUser = testUsers.createUser(role = null)

    val result = changeDisplayName(asset, "Renamed", testUsers.viewerContextFor(otherUser))

    assertWriteDenied(result)
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `an AI agent cannot change a display name`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))

    val result = changeDisplayName(asset, "Renamed", testUsers.aiAgentViewerContext)

    assertWriteDenied(result)
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  private fun saveMetadataFor(
    asset: Asset,
    viewerContext: ViewerContext<AppViewer>,
    displayName: String = "report.pdf",
  ): MutationResult<*> {
    return entClient.documentMetadata
      .create(
        displayName = displayName,
        assetId = asset.id,
      )
      .save(viewerContext)
  }

  private fun changeDisplayName(
    asset: Asset,
    displayName: String,
    viewerContext: ViewerContext<AppViewer>,
  ): MutationResult<*> {
    return entClient.documentMetadata
      .update(metadataOf(asset).id) {
        this.displayName = displayName
      }
      .save(viewerContext)
  }

  private fun metadataOf(asset: Asset): DocumentMetadata {
    return testAssets.findMetadataOf(asset)!!
  }
}
