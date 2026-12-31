package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.DocumentMetadata
import com.caseymcguiredotcom.ent.schema.Role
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
      .create(assetId = asset.id)
      .saveAndLoad(testUsers.viewerContextFor(owner))
      .getOrThrow()

    assertThat(metadata.assetId).isEqualTo(asset.id)
  }

  @Test
  fun `a user who is not an admin cannot create metadata for another user's asset`() {
    val asset = testAssets.createPendingAssetWithoutDocument(testUsers.createUser(role = Role.ADMIN))
    val user = testUsers.createUser(role = null)

    val result = entClient.documentMetadata
      .create(assetId = asset.id)
      .save(testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testAssets.findMetadataOf(asset)).isNull()
  }

  @Test
  fun `an asset cannot have metadata twice`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)

    assertThatThrownBy {
      entClient.documentMetadata
        .create(assetId = asset.id)
        .save(testUsers.viewerContextFor(owner))
        .getOrThrow()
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

  private fun metadataOf(asset: Asset): DocumentMetadata {
    return testAssets.findMetadataOf(asset)!!
  }
}
