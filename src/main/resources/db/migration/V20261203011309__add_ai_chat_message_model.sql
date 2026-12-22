-- entkt migration V20261203011309
-- AddColumn: ai_chat_message.model (text)
-- AddColumn: ai_chat_message.effort (text)

ALTER TABLE "ai_chat_message" ADD COLUMN "model" text;
ALTER TABLE "ai_chat_message" ADD COLUMN "effort" text;
