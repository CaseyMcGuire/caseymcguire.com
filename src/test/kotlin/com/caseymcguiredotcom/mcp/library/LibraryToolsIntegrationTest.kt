package com.caseymcguiredotcom.mcp.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeEmbeddingModel
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetChunk
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.JsonNode
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class LibraryToolsIntegrationTest @Autowired constructor(
  private val mcp: TestMcpClient,
  private val globalIdCodec: GlobalIdCodec,
  private val fakeEmbeddingModel: FakeEmbeddingModel,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {
  companion object {
    private const val FIRST_DIMENSION_USED_BY_THESE_TESTS = 600
    private const val DIMENSIONS_PER_TOPIC = 3
  }

  @Test
  fun `search_library returns the best-matching passages first, with where each is from`() {
    val asset = createIngestedAsset()
    testAssets.createChunk(asset, position = 0, pageNumber = 1, content = "Off topic", embedding = embeddingNear(topic = 0, offTopicBy = 2f))
    testAssets.createChunk(asset, position = 1, pageNumber = 4, content = "On topic", embedding = embeddingNear(topic = 0, offTopicBy = 0f))
    fakeEmbeddingModel.assignEmbedding("library question 0", embeddingNear(topic = 0, offTopicBy = 0f))

    val result = mcp.callTool("search_library", mapOf("query" to "library question 0", "limit" to 2))

    val matches = result.path("matches").values().toList()
    assertThat(matches.map { it.path("text").asString() }).containsExactly("On topic", "Off topic")
    assertThat(matches[0].path("assetId").asString()).isEqualTo(encode(asset))
    assertThat(matches[0].path("assetName").asString()).isEqualTo(testAssets.fetchDisplayNameOf(asset))
    assertThat(matches[0].path("pageNumber").asInt()).isEqualTo(4)
    assertThat(matches[0].path("position").asInt()).isEqualTo(1)
    assertThat(matches[0].path("similarity").asDouble()).isCloseTo(1.0, within(0.0001))
  }

  @Test
  fun `search_library returns 8 passages when no limit is given`() {
    val asset = createIngestedAsset()
    for (position in 0 until 9) {
      testAssets.createChunk(asset, position = position, embedding = embeddingNear(topic = 1, offTopicBy = position / 10f))
    }
    fakeEmbeddingModel.assignEmbedding("library question 1", embeddingNear(topic = 1, offTopicBy = 0f))

    val result = mcp.callTool("search_library", mapOf("query" to "library question 1"))

    assertThat(result.path("matches").size()).isEqualTo(8)
  }

  @Test
  fun `search_library given assetIds returns passages from those documents only`() {
    val searchedAsset = createIngestedAsset()
    val otherAsset = createIngestedAsset()
    testAssets.createChunk(searchedAsset, position = 0, content = "In the searched document", embedding = embeddingNear(topic = 7, offTopicBy = 2f))
    testAssets.createChunk(otherAsset, position = 0, content = "In another document", embedding = embeddingNear(topic = 7, offTopicBy = 0f))
    fakeEmbeddingModel.assignEmbedding("library question 7", embeddingNear(topic = 7, offTopicBy = 0f))

    val result = mcp.callTool(
      "search_library",
      mapOf("query" to "library question 7", "assetIds" to listOf(encode(searchedAsset))),
    )

    val matches = result.path("matches").values().toList()
    assertThat(matches.map { it.path("text").asString() }).containsExactly("In the searched document")
  }

  @Test
  fun `search_library reports an assetId that is not an asset's`() {
    val error = mcp.callToolExpectingError(
      "search_library",
      mapOf("query" to "anything", "assetIds" to listOf("not-an-asset-id")),
    )

    assertThat(error).contains("not-an-asset-id is not an asset id")
  }

  @Test
  fun `search_library reports an assetId of an asset that does not exist`() {
    val idOfNoAsset = globalIdCodec.encode(GqlAsset::class, Long.MAX_VALUE)

    val error = mcp.callToolExpectingError(
      "search_library",
      mapOf("query" to "anything", "assetIds" to listOf(idOfNoAsset)),
    )

    assertThat(error).contains("Asset $idOfNoAsset not found")
  }

  @Test
  fun `search_library reports an empty list of assetIds`() {
    val error = mcp.callToolExpectingError(
      "search_library",
      mapOf("query" to "anything", "assetIds" to emptyList<String>()),
    )

    assertThat(error).contains("the number of assetIds must be between 1 and 20, but was 0")
  }

  @Test
  fun `search_library reports a limit outside the allowed range`() {
    val error = mcp.callToolExpectingError("search_library", mapOf("query" to "anything", "limit" to 21))

    assertThat(error).contains("limit must be between 1 and 20, but was 21")
  }

  @Test
  fun `search_library reports a blank query`() {
    val error = mcp.callToolExpectingError("search_library", mapOf("query" to "  "))

    assertThat(error).contains("A search needs some text to search for")
  }

  @Test
  fun `list_library_assets returns each asset's id, name and status, whoever owns it`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = null), AssetStatus.INGESTED)

    val listedAsset = listEveryAsset().single { it.id == encode(asset) }

    assertThat(listedAsset.name).isEqualTo(testAssets.fetchDisplayNameOf(asset))
    assertThat(listedAsset.status).isEqualTo("INGESTED")
  }

  @Test
  fun `list_library_assets reports an afterId that is not an asset's id`() {
    val wikiId = globalIdCodec.encode(GqlWiki::class, 1)

    val error = mcp.callToolExpectingError("list_library_assets", mapOf("afterId" to wikiId))

    assertThat(error).contains("$wikiId is not an asset id")
  }

  @Test
  fun `find_text_in_library_asset returns the passages containing the text, in reading order, ignoring capitals`() {
    val asset = createIngestedAsset()
    testAssets.createChunk(asset, position = 2, pageNumber = 7, content = "W THE CHALLENGE OF THE FUTURE HENEVER I INTERVIEW")
    testAssets.createChunk(asset, position = 0, pageNumber = 4, content = "Contents 1 The Challenge of the Future 2 Party")
    testAssets.createChunk(asset, position = 1, pageNumber = 5, content = "Preface")

    val result = mcp.callTool(
      "find_text_in_library_asset",
      mapOf("assetId" to encode(asset), "text" to "the challenge of the future"),
    )

    val matches = result.path("matches").values().toList()
    assertThat(result.path("assetName").asString()).isEqualTo(testAssets.fetchDisplayNameOf(asset))
    assertThat(result.path("totalMatches").asInt()).isEqualTo(2)
    assertThat(matches.map { it.path("position").asInt() }).containsExactly(0, 2)
    assertThat(matches.map { it.path("pageNumber").asInt() }).containsExactly(4, 7)
    assertThat(matches[1].path("excerpt").asString()).isEqualTo("W THE CHALLENGE OF THE FUTURE HENEVER I INTERVIEW")
  }

  @Test
  fun `find_text_in_library_asset shows only the text around a match in a long passage`() {
    val asset = createIngestedAsset()
    val content = "a".repeat(200) + " the heading " + "b".repeat(200)
    testAssets.createChunk(asset, position = 0, content = content)

    val result = mcp.callTool("find_text_in_library_asset", mapOf("assetId" to encode(asset), "text" to "the heading"))

    val excerpt = result.path("matches").values().single().path("excerpt").asString()
    assertThat(excerpt).isEqualTo("a".repeat(79) + " the heading " + "b".repeat(79))
  }

  @Test
  fun `find_text_in_library_asset returns at most 25 matches and says how many there are`() {
    val asset = createIngestedAsset()
    for (position in 0 until 27) {
      testAssets.createChunk(asset, position = position, content = "Hitler appears in passage $position")
    }

    val result = mcp.callTool("find_text_in_library_asset", mapOf("assetId" to encode(asset), "text" to "Hitler"))

    assertThat(result.path("matches").size()).isEqualTo(25)
    assertThat(result.path("totalMatches").asInt()).isEqualTo(27)
  }

  @Test
  fun `find_text_in_library_asset looks only in the given document and reports no matches as an empty list`() {
    val asset = createIngestedAsset()
    testAssets.createChunk(createIngestedAsset(), position = 0, content = "Stalingrad")

    val result = mcp.callTool("find_text_in_library_asset", mapOf("assetId" to encode(asset), "text" to "Stalingrad"))

    assertThat(result.path("matches").size()).isEqualTo(0)
    assertThat(result.path("totalMatches").asInt()).isEqualTo(0)
  }

  @Test
  fun `find_text_in_library_asset reports blank text and an asset that does not exist`() {
    val asset = createIngestedAsset()
    val missingAssetId = globalIdCodec.encode(GqlAsset::class, Long.MAX_VALUE)

    val blankTextError = mcp.callToolExpectingError("find_text_in_library_asset", mapOf("assetId" to encode(asset), "text" to "  "))
    val missingAssetError = mcp.callToolExpectingError("find_text_in_library_asset", mapOf("assetId" to missingAssetId, "text" to "anything"))

    assertThat(blankTextError).contains("text must not be blank")
    assertThat(missingAssetError).contains("Asset $missingAssetId not found")
  }

  @Test
  fun `get_library_asset_table_of_contents returns the document's table of contents, nested, with the page each entry starts on`() {
    val asset = createIngestedAsset()
    testAssets.saveTableOfContents(
      asset,
      listOf(
        tableOfContentsEntry("Part One", pageNumber = 2, children = listOf(tableOfContentsEntry("Chapter 1", 2), tableOfContentsEntry("Chapter 2", 4))),
        tableOfContentsEntry("Part Two", pageNumber = 5),
      ),
    )

    val result = mcp.callTool("get_library_asset_table_of_contents", mapOf("assetId" to encode(asset)))

    assertThat(result.path("assetId").asString()).isEqualTo(encode(asset))
    assertThat(result.path("assetName").asString()).isEqualTo(testAssets.fetchDisplayNameOf(asset))
    val partOne = result.path("entries").path(0)
    val partTwo = result.path("entries").path(1)
    assertThat(describe(partOne)).isEqualTo("Part One, page 2")
    assertThat(partOne.path("children").values().map { describe(it) }).containsExactly("Chapter 1, page 2", "Chapter 2, page 4")
    assertThat(describe(partTwo)).isEqualTo("Part Two, page 5")
    assertThat(partTwo.path("children").isEmpty).isTrue()
  }

  @Test
  fun `get_library_asset_table_of_contents gives no page for an entry that has none`() {
    val asset = createIngestedAsset()
    testAssets.saveTableOfContents(asset, listOf(tableOfContentsEntry("Nowhere", pageNumber = null)))

    val result = mcp.callTool("get_library_asset_table_of_contents", mapOf("assetId" to encode(asset)))

    val entry = result.path("entries").path(0)
    assertThat(entry.path("title").asString()).isEqualTo("Nowhere")
    assertThat(entry.path("pageNumber").isNull).isTrue()
  }

  @Test
  fun `get_library_asset_table_of_contents returns no entries for an empty table of contents and for one that has not been read`() {
    val assetWithEmptyTableOfContents = createIngestedAsset()
    testAssets.saveTableOfContents(assetWithEmptyTableOfContents, emptyList())
    val assetWithUnreadTableOfContents = createIngestedAsset()

    val emptyResult = mcp.callTool("get_library_asset_table_of_contents", mapOf("assetId" to encode(assetWithEmptyTableOfContents)))
    val unreadResult = mcp.callTool("get_library_asset_table_of_contents", mapOf("assetId" to encode(assetWithUnreadTableOfContents)))

    assertThat(emptyResult.path("entries").isEmpty).isTrue()
    assertThat(unreadResult.path("entries").isEmpty).isTrue()
  }

  @Test
  fun `get_library_asset_table_of_contents reports an asset that does not exist`() {
    val missingAssetId = globalIdCodec.encode(GqlAsset::class, -1L)

    val error = mcp.callToolExpectingError("get_library_asset_table_of_contents", mapOf("assetId" to missingAssetId))

    assertThat(error).contains("not found")
  }

  @Test
  fun `read_library_asset reads from the first passage on a page and says where the next read starts`() {
    val asset = createIngestedAsset()
    createChunkOnEachPage(asset, pageNumbers = listOf(1, 2, 2, 3, 4))

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset), "fromPage" to 2, "count" to 2))

    assertThat(result.path("passages").values().map { it.path("position").asInt() }).containsExactly(1, 2)
    assertThat(result.path("passages").values().map { it.path("pageNumber").asInt() }).containsExactly(2, 2)
    assertThat(result.path("nextFromPosition").asInt()).isEqualTo(3)
  }

  @Test
  fun `read_library_asset stops after the page given as toPage, and says there is no more`() {
    val asset = createIngestedAsset()
    createChunkOnEachPage(asset, pageNumbers = listOf(1, 2, 2, 3, 4))

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset), "fromPage" to 2, "toPage" to 3))

    assertThat(result.path("passages").values().map { it.path("pageNumber").asInt() }).containsExactly(2, 2, 3)
    assertThat(result.path("nextFromPosition").isNull).isTrue()
  }

  @Test
  fun `read_library_asset with toPage says where to read on when the pages hold more than was asked for`() {
    val asset = createIngestedAsset()
    createChunkOnEachPage(asset, pageNumbers = listOf(1, 2, 2, 3, 4))

    val firstRead = mcp.callTool(
      "read_library_asset",
      mapOf("assetId" to encode(asset), "fromPage" to 2, "toPage" to 3, "count" to 2),
    )
    val secondRead = mcp.callTool(
      "read_library_asset",
      mapOf("assetId" to encode(asset), "fromPosition" to firstRead.path("nextFromPosition").asInt(), "toPage" to 3),
    )

    assertThat(firstRead.path("nextFromPosition").asInt()).isEqualTo(3)
    assertThat(secondRead.path("passages").values().map { it.path("pageNumber").asInt() }).containsExactly(3)
    assertThat(secondRead.path("nextFromPosition").isNull).isTrue()
  }

  @Test
  fun `read_library_asset refuses a toPage before the first page or before fromPage`() {
    val asset = createIngestedAsset()

    val zeroError = mcp.callToolExpectingError("read_library_asset", mapOf("assetId" to encode(asset), "toPage" to 0))
    val beforeStartError = mcp.callToolExpectingError(
      "read_library_asset",
      mapOf("assetId" to encode(asset), "fromPage" to 5, "toPage" to 4),
    )

    assertThat(zeroError).contains("toPage must be between 1 and")
    assertThat(beforeStartError).contains("toPage must be between 5 and")
  }

  @Test
  fun `read_library_asset starts on the next page with text when the page asked for has none`() {
    val asset = createIngestedAsset()
    createChunkOnEachPage(asset, pageNumbers = listOf(1, 3, 4))

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset), "fromPage" to 2, "count" to 1))

    assertThat(result.path("passages").values().map { it.path("pageNumber").asInt() }).containsExactly(3)
  }

  @Test
  fun `read_library_asset returns no passages from a page after the last one with text`() {
    val asset = createIngestedAsset()
    createChunkOnEachPage(asset, pageNumbers = listOf(1, 2))

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset), "fromPage" to 9))

    assertThat(result.path("passages").isEmpty).isTrue()
    assertThat(result.path("nextFromPosition").isNull).isTrue()
  }

  @Test
  fun `read_library_asset refuses a page and a position together, and a page below 1`() {
    val asset = createIngestedAsset()

    val bothError = mcp.callToolExpectingError(
      "read_library_asset",
      mapOf("assetId" to encode(asset), "fromPage" to 2, "fromPosition" to 3),
    )
    val pageError = mcp.callToolExpectingError("read_library_asset", mapOf("assetId" to encode(asset), "fromPage" to 0))

    assertThat(bothError).contains("Give fromPosition or fromPage, not both")
    assertThat(pageError).contains("fromPage must be between 1 and")
  }

  @Test
  fun `read_library_asset returns an asset's passages in reading order`() {
    val asset = createIngestedAsset()
    testAssets.createChunk(asset, position = 1, pageNumber = 2, content = "Second")
    testAssets.createChunk(asset, position = 0, pageNumber = 1, content = "First")

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset)))

    assertThat(result.path("assetName").asString()).isEqualTo(testAssets.fetchDisplayNameOf(asset))
    assertThat(result.path("passages").values().map { it.path("text").asString() }).containsExactly("First", "Second")
    assertThat(result.path("passages").values().map { it.path("pageNumber").asInt() }).containsExactly(1, 2)
    assertThat(result.path("nextFromPosition").isNull).isTrue()
  }

  @Test
  fun `read_library_asset reads on from a position and says where the next read starts`() {
    val asset = createIngestedAsset()
    for (position in 0 until 5) {
      testAssets.createChunk(asset, position = position, content = "Passage $position")
    }

    val result = mcp.callTool("read_library_asset", mapOf("assetId" to encode(asset), "fromPosition" to 1, "count" to 2))

    assertThat(result.path("passages").values().map { it.path("text").asString() }).containsExactly("Passage 1", "Passage 2")
    assertThat(result.path("nextFromPosition").asInt()).isEqualTo(3)
  }

  @Test
  fun `read_library_asset reports an asset that does not exist`() {
    val missingAssetId = globalIdCodec.encode(GqlAsset::class, Long.MAX_VALUE)

    val error = mcp.callToolExpectingError("read_library_asset", mapOf("assetId" to missingAssetId))

    assertThat(error).contains("Asset $missingAssetId not found")
  }

  @Test
  fun `read_library_asset reports a count outside the allowed range`() {
    val asset = createIngestedAsset()

    val error = mcp.callToolExpectingError("read_library_asset", mapOf("assetId" to encode(asset), "count" to 0))

    assertThat(error).contains("count must be between 1 and 50, but was 0")
  }

  private data class ListedAsset(val id: String, val name: String, val status: String)

  private fun listEveryAsset(): List<ListedAsset> {
    val listedAssets = mutableListOf<ListedAsset>()
    var result = mcp.callTool("list_library_assets")

    while (true) {
      listedAssets += result.path("assets").values().map {
        ListedAsset(it.path("id").asString(), it.path("name").asString(), it.path("status").asString())
      }
      if (result.path("nextAfterId").isNull) {
        break
      }
      result = mcp.callTool("list_library_assets", mapOf("afterId" to result.path("nextAfterId").asString()))
    }

    return listedAssets
  }

  private fun createIngestedAsset(): Asset {
    return testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.INGESTED)
  }

  private fun tableOfContentsEntry(title: String, pageNumber: Int?, children: List<TableOfContentsEntry> = emptyList()): TableOfContentsEntry {
    return TableOfContentsEntry(title = title, pageNumber = pageNumber, children = children)
  }

  private fun createChunkOnEachPage(asset: Asset, pageNumbers: List<Int>) {
    pageNumbers.forEachIndexed { position, pageNumber ->
      testAssets.createChunk(asset, position = position, pageNumber = pageNumber)
    }
  }

  private fun describe(entry: JsonNode): String {
    return "${entry.path("title").asString()}, page ${entry.path("pageNumber").asInt()}"
  }

  private fun encode(asset: Asset): String {
    return globalIdCodec.encode(GqlAsset::class, asset.id)
  }

  private fun embeddingNear(topic: Int, offTopicBy: Float): FloatArray {
    val embedding = FloatArray(AssetChunk.EMBEDDING_DIMENSIONS)
    val firstDimensionOfTopic = FIRST_DIMENSION_USED_BY_THESE_TESTS + topic * DIMENSIONS_PER_TOPIC

    embedding[firstDimensionOfTopic] = 1f
    embedding[firstDimensionOfTopic + 1] = -1f
    embedding[firstDimensionOfTopic + 2] = offTopicBy

    return embedding
  }
}
