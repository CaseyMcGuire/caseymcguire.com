-- entkt migration V20261203011317
-- AddColumn: ai_chat_message.thinking_summary (text)

ALTER TABLE "ai_chat_message" ADD COLUMN "thinking_summary" text;
