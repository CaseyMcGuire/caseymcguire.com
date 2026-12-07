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

  val createdAt by instant("created_at")
    .defaultNow()
    .immutable()

  val byChatAndId = index("ai_chat_message_chat_id_id_idx", chat.fk, id)
}
