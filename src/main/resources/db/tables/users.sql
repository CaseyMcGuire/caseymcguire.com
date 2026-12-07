-- create "users" table
CREATE TABLE "users" (
  "id" serial NOT NULL,
  "role" text NULL,
  "password" text NOT NULL,
  "email" text NOT NULL,
  PRIMARY KEY ("id")
);
-- create index "idx_users_email_unique" to table: "users"
CREATE UNIQUE INDEX "idx_users_email_unique" ON "users" ("email");
