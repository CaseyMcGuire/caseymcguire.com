-- entkt migration V20261203011310
-- CreateTable: asset
-- AddIndex: asset (storage_bucket, storage_key) unique
-- AddIndex: asset (user_id, created_at)
-- AddForeignKey: asset.user_id -> users.id

CREATE TABLE "asset" (
  "id" bigserial PRIMARY KEY,
  "display_name" text NOT NULL,
  "storage_bucket" text NOT NULL,
  "storage_key" text NOT NULL,
  "file_type" text,
  "size_in_bytes" bigint,
  "status" text NOT NULL,
  "failure_reason" text,
  "created_at" timestamptz DEFAULT now() NOT NULL,
  "user_id" integer NOT NULL
);
CREATE UNIQUE INDEX "asset_storage_bucket_key_idx" ON "asset" ("storage_bucket", "storage_key");
CREATE INDEX "asset_user_id_created_at_idx" ON "asset" ("user_id", "created_at");
ALTER TABLE "asset" ADD CONSTRAINT "fk_asset_user_id" FOREIGN KEY ("user_id") REFERENCES "users" ("id") ON DELETE CASCADE;
