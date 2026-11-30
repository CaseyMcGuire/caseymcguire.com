-- create "users" table
CREATE TABLE "users" (
  "id" serial NOT NULL,
  "role" text NULL,
  "password" text NOT NULL,
  "email" text NOT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "users_email_key" UNIQUE ("email")
);
