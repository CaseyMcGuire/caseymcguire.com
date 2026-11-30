-- modify "ai_chat_message" table; values are uppercased to match the Kotlin enum constant names
ALTER TABLE "ai_chat_message" ALTER COLUMN "role" TYPE text USING upper("role"::text);
-- drop enum type "ai_chat_message_role"
DROP TYPE "ai_chat_message_role";
