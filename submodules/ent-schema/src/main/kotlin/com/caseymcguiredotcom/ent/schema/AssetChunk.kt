package com.caseymcguiredotcom.ent.schema

import entkt.postgres.vector.VectorMetric
import entkt.postgres.vector.hnsw
import entkt.postgres.vector.postgresVector
import entkt.postgres.vector.postgresVectorIndex
import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class AssetChunk : EntSchema(
  tableName = "asset_chunk",
  clientName = "assetChunks",
  comment = "A passage of an asset's text, with the embedding that search matches against.",
) {
  companion object {
    const val EMBEDDING_DIMENSIONS = 1536
  }

  override val id = EntId.long()

  val asset by belongsTo<Asset>("asset_id")
    .onDelete(OnDelete.CASCADE)
    .immutable()

  val position by int("position")
    .immutable()
    .comment("The chunk's index among the asset's chunks, in reading order, starting at 0.")

  val pageNumber by int("page_number")
    .immutable()
    .comment("The page of the file the chunk's text is on, counting from 1.")

  val content by string("content")
    .immutable()
    .comment("The chunk's text.")

  val embedding by postgresVector("embedding", dimensions = EMBEDDING_DIMENSIONS)
    .immutable()
    .comment("The embedding of the content.")

  val byAssetAndPosition = index("asset_chunk_asset_id_position_idx", asset.fk, position).unique()

  val byEmbedding = postgresVectorIndex("asset_chunk_embedding_idx", embedding).hnsw(VectorMetric.Cosine)
}
