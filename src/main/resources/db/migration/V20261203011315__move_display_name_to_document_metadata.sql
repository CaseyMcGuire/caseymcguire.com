-- entkt migration V20261203011315
-- AddColumn: document_metadata.display_name (text NOT NULL)
-- DropColumn: asset.display_name

-- The display name describes a document, so it moves from the asset to the asset's metadata.

-- Add the column without requiring a value yet, because the existing rows have none.
ALTER TABLE "document_metadata" ADD COLUMN "display_name" text;

-- Give each metadata row the name its asset has now.
UPDATE "document_metadata" SET "display_name" = "asset"."display_name" FROM "asset" WHERE "asset"."id" = "document_metadata"."asset_id";

-- Every row has a name now, so require one from here on.
ALTER TABLE "document_metadata" ALTER COLUMN "display_name" SET NOT NULL;

-- The names have been copied, so remove the asset's own column.
ALTER TABLE "asset" DROP COLUMN "display_name";
