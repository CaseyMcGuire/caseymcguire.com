-- drop index "ai_chat_user_id_updated_at_idx" from table: "ai_chat"
DROP INDEX "ai_chat_user_id_updated_at_idx";
-- modify "ai_chat" table
ALTER TABLE "ai_chat" DROP CONSTRAINT "ai_chat_conversation_id_key";
-- create index "ai_chat_user_id_updated_at_idx" to table: "ai_chat"
CREATE INDEX "ai_chat_user_id_updated_at_idx" ON "ai_chat" ("user_id", "updated_at");
-- create index "idx_ai_chat_conversation_id_unique" to table: "ai_chat"
CREATE UNIQUE INDEX "idx_ai_chat_conversation_id_unique" ON "ai_chat" ("conversation_id");
-- modify "users" table
ALTER TABLE "users" DROP CONSTRAINT "users_email_key";
-- create index "idx_users_email_unique" to table: "users"
CREATE UNIQUE INDEX "idx_users_email_unique" ON "users" ("email");
-- modify "wiki_folders" table
ALTER TABLE "wiki_folders" DROP CONSTRAINT "wiki_folders_root_parent_consistency", DROP CONSTRAINT "wiki_folders_wiki_id_id_unique";
-- create index "wiki_folders_wiki_id_id_unique" to table: "wiki_folders"
CREATE UNIQUE INDEX "wiki_folders_wiki_id_id_unique" ON "wiki_folders" ("wiki_id", "id");
-- modify "wiki_users" table
ALTER TABLE "wiki_users" DROP CONSTRAINT "wiki_users_user_id_wiki_id_unique";
-- create index "wiki_users_user_id_wiki_id_unique" to table: "wiki_users"
CREATE UNIQUE INDEX "wiki_users_user_id_wiki_id_unique" ON "wiki_users" ("user_id", "wiki_id");
-- modify "wikis" table
ALTER TABLE "wikis" DROP CONSTRAINT "wikis_name_unique";
-- create index "idx_wikis_name_unique" to table: "wikis"
CREATE UNIQUE INDEX "idx_wikis_name_unique" ON "wikis" ("name");
-- Atlas treats CURRENT_TIMESTAMP and now() as the same default, so these are written by hand
ALTER TABLE "ai_chat" ALTER COLUMN "created_at" SET DEFAULT now(), ALTER COLUMN "updated_at" SET DEFAULT now();
ALTER TABLE "ai_chat_message" ALTER COLUMN "created_at" SET DEFAULT now();
ALTER TABLE "wikis" ALTER COLUMN "created_at" SET DEFAULT now();
