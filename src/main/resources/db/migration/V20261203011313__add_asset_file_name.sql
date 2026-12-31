-- entkt migration V20261203011313
-- AddColumn: asset.file_name (text NOT NULL)

-- Until now an asset's display name could not be changed, so every existing asset's display name
-- is still the name of its uploaded file. The column is added empty, filled from the display name,
-- and only then made required.
ALTER TABLE "asset" ADD COLUMN "file_name" text;
UPDATE "asset" SET "file_name" = "display_name";
ALTER TABLE "asset" ALTER COLUMN "file_name" SET NOT NULL;
