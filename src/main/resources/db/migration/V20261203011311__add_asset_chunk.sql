-- entkt migration V20261203011311
-- CreateExtension: vector
-- CreateTable: asset_chunk
-- AddIndex: asset_chunk (asset_id, position) unique
-- AddIndex: asset_chunk (embedding)
-- AddForeignKey: asset_chunk.asset_id -> asset.id

CREATE EXTENSION IF NOT EXISTS "vector";
CREATE TABLE "asset_chunk" (
  "id" bigserial PRIMARY KEY,
  "position" integer NOT NULL,
  "page_number" integer NOT NULL,
  "content" text NOT NULL,
  "embedding" vector(1536) NOT NULL,
  "asset_id" bigint NOT NULL
);
CREATE UNIQUE INDEX "asset_chunk_asset_id_position_idx" ON "asset_chunk" ("asset_id", "position");
CREATE INDEX "asset_chunk_embedding_idx" ON "asset_chunk" USING hnsw ("embedding" vector_cosine_ops);
ALTER TABLE "asset_chunk" ADD CONSTRAINT "fk_asset_chunk_asset_id" FOREIGN KEY ("asset_id") REFERENCES "asset" ("id") ON DELETE CASCADE;
