package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.postgres.vector.PgVector
import entkt.runtime.result.deniedAsNull
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.ent.schema.AssetChunk as SchemaAssetChunk

class AssetChunkPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `an asset's owner can load its chunks`() {
    val owner = testUsers.createUser(role = null)
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(owner))

    val loadedChunk = entClient.assetChunks
      .findById(testUsers.viewerContextFor(owner), chunk.id)
      .getOrThrow()

    assertThat(loadedChunk).isEqualTo(chunk)
  }

  @Test
  fun `an admin can load the chunks of another user's asset`() {
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(testUsers.createUser(role = null)))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val loadedChunk = entClient.assetChunks
      .findById(testUsers.viewerContextFor(admin), chunk.id)
      .getOrThrow()

    assertThat(loadedChunk).isEqualTo(chunk)
  }

  @Test
  fun `a user who is not an admin cannot load the chunks of another user's asset`() {
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN)))
    val user = testUsers.createUser(role = null)

    val result = entClient.assetChunks.findById(testUsers.viewerContextFor(user), chunk.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an AI agent can load the chunks of any user's asset`() {
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(testUsers.createUser(role = null)))

    val loadedChunk = entClient.assetChunks
      .findById(testUsers.aiAgentViewerContext, chunk.id)
      .getOrThrow()

    assertThat(loadedChunk).isEqualTo(chunk)
  }

  @Test
  fun `an anonymous viewer cannot load a chunk`() {
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN)))

    val result = entClient.assetChunks.findById(testUsers.anonymousViewerContext, chunk.id)

    assertLoadDenied(result)
  }

  @Test
  fun `a query that tolerates denied rows returns only the chunks of assets the viewer can load`() {
    val user = testUsers.createUser(role = null)
    val ownChunk = testAssets.createChunk(testAssets.createPendingAsset(user))
    val otherChunk = testAssets.createChunk(testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN)))

    val loadableChunks = entClient.assetChunks
      .query {
        where(AssetChunk.id `in` listOf(ownChunk.id, otherChunk.id))
      }
      .all(testUsers.viewerContextFor(user))
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()

    assertThat(loadableChunks).containsExactly(ownChunk)
  }

  @Test
  fun `deleting an asset deletes its chunks`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(owner)
    val chunk = testAssets.createChunk(asset)

    entClient.assets.deleteById(testUsers.viewerContextFor(owner), asset.id).getOrThrow()

    assertThat(testAssets.findChunk(chunk)).isNull()
  }

  @Test
  fun `an admin cannot create a chunk, even for their own asset`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val asset = testAssets.createPendingAsset(admin)

    val result = entClient.assetChunks
      .create(
        position = 0,
        pageNumber = 1,
        content = "text",
        embedding = PgVector.of(FloatArray(SchemaAssetChunk.EMBEDDING_DIMENSIONS) { 0.1f }),
        assetId = asset.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
  }

  @Test
  fun `an admin cannot delete a chunk`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chunk = testAssets.createChunk(testAssets.createPendingAsset(admin))

    val result = entClient.assetChunks.deleteById(testUsers.viewerContextFor(admin), chunk.id)

    assertWriteDenied(result)
    assertThat(testAssets.findChunk(chunk)).isNotNull()
  }
}
