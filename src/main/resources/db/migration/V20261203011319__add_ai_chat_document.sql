-- entkt migration V20261203011319
-- CreateTable: ai_chat_document
-- AddIndex: ai_chat_document (chat_id, asset_id) unique
-- AddIndex: ai_chat_document (asset_id)
-- AddForeignKey: ai_chat_document.chat_id -> ai_chat.id
-- AddForeignKey: ai_chat_document.asset_id -> asset.id

CREATE TABLE "ai_chat_document" (
  "id" bigserial PRIMARY KEY,
  "chat_id" bigint NOT NULL,
  "asset_id" bigint NOT NULL
);
CREATE UNIQUE INDEX "ai_chat_document_chat_id_asset_id_idx" ON "ai_chat_document" ("chat_id", "asset_id");
CREATE INDEX "ai_chat_document_asset_id_idx" ON "ai_chat_document" ("asset_id");
ALTER TABLE "ai_chat_document" ADD CONSTRAINT "fk_ai_chat_document_chat_id__id" FOREIGN KEY ("chat_id") REFERENCES "ai_chat" ("id") ON DELETE CASCADE;
ALTER TABLE "ai_chat_document" ADD CONSTRAINT "fk_ai_chat_document_asset_id__id" FOREIGN KEY ("asset_id") REFERENCES "asset" ("id") ON DELETE CASCADE;
