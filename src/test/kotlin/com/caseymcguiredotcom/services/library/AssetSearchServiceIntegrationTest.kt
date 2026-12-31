package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeEmbeddingModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.schema.AssetChunk
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import entkt.runtime.result.EntPrivacyDeniedException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.Assertions.within
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class AssetSearchServiceIntegrationTest @Autowired constructor(
  private val assetSearchService: AssetSearchService,
  private val fakeEmbeddingModel: FakeEmbeddingModel,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {
  companion object {
    private const val DIMENSIONS_PER_TOPIC = 3
  }

  @Test
  fun `the passages nearest in meaning to the query come first, each with its asset`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    val furthest = testAssets.createChunk(asset, position = 0, embedding = embeddingNear(topic = 0, offTopicBy = 2f))
    val nearest = testAssets.createChunk(asset, position = 1, embedding = embeddingNear(topic = 0, offTopicBy = 0f))
    val nearer = testAssets.createChunk(asset, position = 2, embedding = embeddingNear(topic = 0, offTopicBy = 0.5f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 0", embeddingNear(topic = 0, offTopicBy = 0f))

    val results = assetSearchService.search("a question on topic 0", limit = 3)

    assertThat(results.map { it.chunk }).containsExactly(nearest, nearer, furthest)
    assertThat(results.map { it.asset.id }).containsOnly(asset.id)
  }

  @Test
  fun `a passage that matches the query exactly has a similarity of 1, and less similar passages score lower`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    testAssets.createChunk(asset, position = 0, embedding = embeddingNear(topic = 1, offTopicBy = 0f))
    testAssets.createChunk(asset, position = 1, embedding = embeddingNear(topic = 1, offTopicBy = 1f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 1", embeddingNear(topic = 1, offTopicBy = 0f))

    val results = assetSearchService.search("a question on topic 1", limit = 2)

    assertThat(results[0].similarity).isCloseTo(1.0, within(0.0001))
    assertThat(results[1].similarity).isCloseTo(0.8165, within(0.0001))
  }

  @Test
  fun `no more passages are returned than the limit`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    val nearest = testAssets.createChunk(asset, position = 0, embedding = embeddingNear(topic = 2, offTopicBy = 0f))
    testAssets.createChunk(asset, position = 1, embedding = embeddingNear(topic = 2, offTopicBy = 1f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 2", embeddingNear(topic = 2, offTopicBy = 0f))

    val results = assetSearchService.search("a question on topic 2", limit = 1)

    assertThat(results.map { it.chunk }).containsExactly(nearest)
  }

  @Test
  fun `passages from different assets each come with their own asset`() {
    val admin = testUsers.logInAsAdmin()
    val firstAsset = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    val secondAsset = testAssets.createAssetWithStatus(admin, AssetStatus.INGESTED)
    testAssets.createChunk(firstAsset, embedding = embeddingNear(topic = 3, offTopicBy = 0f))
    testAssets.createChunk(secondAsset, embedding = embeddingNear(topic = 3, offTopicBy = 0.5f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 3", embeddingNear(topic = 3, offTopicBy = 0f))

    val results = assetSearchService.search("a question on topic 3", limit = 2)

    assertThat(results.map { it.asset.id }).containsExactly(firstAsset.id, secondAsset.id)
  }

  @Test
  fun `a search within given assets returns only their passages, even when another asset matches better`() {
    val owner = testUsers.logInAsAdmin()
    val searchedAsset = testAssets.createAssetWithStatus(owner, AssetStatus.INGESTED)
    val otherAsset = testAssets.createAssetWithStatus(owner, AssetStatus.INGESTED)
    val weakMatch = testAssets.createChunk(searchedAsset, position = 0, embedding = embeddingNear(topic = 6, offTopicBy = 2f))
    testAssets.createChunk(otherAsset, position = 0, embedding = embeddingNear(topic = 6, offTopicBy = 0f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 6", embeddingNear(topic = 6, offTopicBy = 0f))

    val results = assetSearchService.search("a question on topic 6", limit = 5, assetIdsToSearch = listOf(searchedAsset.id))

    assertThat(results.map { it.chunk }).containsExactly(weakMatch)
  }

  @Test
  fun `a search fails for a viewer who cannot load a matching passage`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.INGESTED)
    testAssets.createChunk(asset, embedding = embeddingNear(topic = 4, offTopicBy = 0f))
    fakeEmbeddingModel.assignEmbedding("a question on topic 4", embeddingNear(topic = 4, offTopicBy = 0f))
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThatThrownBy { assetSearchService.search("a question on topic 4", limit = 1) }
      .isInstanceOf(EntPrivacyDeniedException::class.java)
  }

  @Test
  fun `a blank query is rejected without asking for an embedding`() {
    testUsers.logInAsAdmin()
    val batchesBefore = fakeEmbeddingModel.requestedBatches.size

    assertThatThrownBy { assetSearchService.search("   ", limit = 5) }
      .isInstanceOf(InvalidInputException::class.java)

    assertThat(fakeEmbeddingModel.requestedBatches).hasSize(batchesBefore)
  }

  private fun embeddingNear(topic: Int, offTopicBy: Float): FloatArray {
    val embedding = FloatArray(AssetChunk.EMBEDDING_DIMENSIONS)
    val firstDimensionOfTopic = topic * DIMENSIONS_PER_TOPIC

    embedding[firstDimensionOfTopic] = 1f
    embedding[firstDimensionOfTopic + 1] = -1f
    embedding[firstDimensionOfTopic + 2] = offTopicBy

    return embedding
  }
}
