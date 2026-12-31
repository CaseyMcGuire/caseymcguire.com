-- entkt migration V20261203011314
-- CreateTable: document_metadata
-- AddIndex: document_metadata (asset_id) unique
-- AddForeignKey: document_metadata.asset_id -> asset.id

CREATE TABLE "document_metadata" (
  "id" bigserial PRIMARY KEY,
  "asset_id" bigint NOT NULL
);
CREATE UNIQUE INDEX "idx_document_metadata_asset_id_unique" ON "document_metadata" ("asset_id");
ALTER TABLE "document_metadata" ADD CONSTRAINT "fk_document_metadata_asset_id" FOREIGN KEY ("asset_id") REFERENCES "asset" ("id") ON DELETE CASCADE;

-- Until now every asset was a Library document, so each existing asset gets its metadata row.
INSERT INTO "document_metadata" ("asset_id") SELECT "id" FROM "asset";
