-- entkt migration V20261203011316
-- AddColumn: document_metadata.table_of_contents (jsonb)

ALTER TABLE "document_metadata" ADD COLUMN "table_of_contents" jsonb;
