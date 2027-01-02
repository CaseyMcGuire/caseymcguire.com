-- entkt migration V20261203011318
-- CreateTable: remember_me_token
-- AddIndex: remember_me_token (series) unique
-- AddIndex: remember_me_token (user_id)
-- AddForeignKey: remember_me_token.user_id -> users.id

CREATE TABLE "remember_me_token" (
  "id" bigserial PRIMARY KEY,
  "series" text NOT NULL,
  "token_value" text NOT NULL,
  "last_used_at" timestamptz NOT NULL,
  "user_id" integer NOT NULL
);
CREATE UNIQUE INDEX "idx_remember_me_token_series_unique" ON "remember_me_token" ("series");
CREATE INDEX "remember_me_token_user_id_idx" ON "remember_me_token" ("user_id");
ALTER TABLE "remember_me_token" ADD CONSTRAINT "fk_remember_me_token_user_id__id" FOREIGN KEY ("user_id") REFERENCES "users" ("id") ON DELETE CASCADE;
