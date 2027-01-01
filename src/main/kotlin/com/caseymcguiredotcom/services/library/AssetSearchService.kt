package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.services.SessionService
import entkt.postgres.vector.PgVector
import entkt.postgres.vector.cosineDistance
import entkt.runtime.privacy.ViewerContext
import org.springframework.stereotype.Service
import kotlin.math.sqrt

@Service
class AssetSearchService(
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val embeddingService: EmbeddingService,
) {
  fun search(query: String, limit: Int, assetIdsToSearch: List<Long>? = null): List<AssetSearchResult> {
    requireQueryHasText(query)

    val viewerContext = sessionService.getViewerContext()
    val queryEmbedding = embeddingService.fetchEmbeddings(listOf(query)).single()

    val nearestChunks = fetchNearestChunks(queryEmbedding, limit, assetIdsToSearch, viewerContext)
    val assetsById = fetchAssetsById(nearestChunks.map { it.assetId }.distinct(), viewerContext)

    return nearestChunks.map { chunk ->
      AssetSearchResult(
        asset = assetsById.getValue(chunk.assetId),
        chunk = chunk,
        similarity = calculateCosineSimilarity(queryEmbedding, chunk.embedding.toFloatArray()),
      )
    }
  }

  private fun requireQueryHasText(query: String) {
    if (query.isBlank()) {
      throw InvalidInputException("A search needs some text to search for")
    }
  }

  /**
   * Not filtered by owner: every viewer who can search today can load every asset. If the Library opens
   * to other users, filter by owner here, because a chunk the viewer cannot load fails the whole search.
   */
  private fun fetchNearestChunks(
    queryEmbedding: FloatArray,
    limit: Int,
    assetIdsToSearch: List<Long>?,
    viewerContext: ViewerContext<AppViewer>,
  ): List<AssetChunk> {
    return entClient.assetChunks
      .query {
        if (assetIdsToSearch != null) {
          where(AssetChunk.assetId `in` assetIdsToSearch)
        }
        orderBy(AssetChunk.embedding.cosineDistance(PgVector.of(queryEmbedding)).asc())
        limit(limit)
      }
      .all(viewerContext)
      .getOrThrow()
  }

  private fun fetchAssetsById(assetIds: List<Long>, viewerContext: ViewerContext<AppViewer>): Map<Long, Asset> {
    return entClient.assets
      .query {
        where(Asset.id `in` assetIds)
        loadMetadata()
      }
      .all(viewerContext)
      .getOrThrow()
      .associateBy { it.id }
  }

  private fun calculateCosineSimilarity(first: FloatArray, second: FloatArray): Double {
    var dotProduct = 0.0
    var firstLengthSquared = 0.0
    var secondLengthSquared = 0.0

    for (index in first.indices) {
      dotProduct += first[index] * second[index]
      firstLengthSquared += first[index] * first[index]
      secondLengthSquared += second[index] * second[index]
    }

    return dotProduct / (sqrt(firstLengthSquared) * sqrt(secondLengthSquared))
  }
}
