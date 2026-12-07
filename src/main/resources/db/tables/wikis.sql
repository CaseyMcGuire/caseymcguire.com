-- create "wikis" table
CREATE TABLE "wikis" (
  "id" serial NOT NULL,
  "name" text NOT NULL,
  "created_at" timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY ("id")
);
-- create index "idx_wikis_name_unique" to table: "wikis"
CREATE UNIQUE INDEX "idx_wikis_name_unique" ON "wikis" ("name");
