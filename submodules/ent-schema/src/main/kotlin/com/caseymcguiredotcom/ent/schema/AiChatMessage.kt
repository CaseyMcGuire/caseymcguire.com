package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

enum class AiChatMessageRole { USER, ASSISTANT, SYSTEM, TOOL }

class AiChatMessage : EntSchema(
  "ai_chat_message",
  clientName = "aiChatMessages",
  comment = "One message in an AI chat.",
) {
  override val id = EntId.long()

  val chat by belongsTo<AiChat>("chat_id", constraintName = "ai_chat_message_chat_id_fk")
    .onDelete(OnDelete.CASCADE)

  val role by enum<AiChatMessageRole>("role")
    .comment("Who the message is from.")

  val content by string("content")

  val model by enum<AiChatModel>("model")
    .nullable()
    .comment("The AI model that wrote an assistant message. Null on other messages and on ones written before this was recorded.")

  val effort by string("effort")
    .nullable()
    .comment("The effort setting sent to the model with the request, in its provider's own words. Null when the model's default was used.")

  val thinkingSummary by string("thinking_summary")
    .nullable()
    .comment("The summary of its thinking that the AI model gave with an assistant message. Null when it gave none, and on other messages.")

  val createdAt by instant("created_at")
    .defaultNow()
    .immutable()

  val byChatAndId = index("ai_chat_message_chat_id_id_idx", chat.fk, id)
}
