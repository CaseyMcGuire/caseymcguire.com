package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class AiChat : EntSchema(
  "ai_chat",
  clientName = "aiChats",
  comment = "A conversation between a user and the AI assistant.",
) {
  override val id = EntId.long()

  val conversationId by uuid("conversation_id")
    .uniqueIndex()
    .comment("The chat's public identifier: a random UUID that clients use to refer to it.")

  val title by string("title")
    .comment("The chat's title: its first message, cut to 80 characters.")

  val user by belongsTo<User>("user_id", constraintName = "fk_chat_user_id__id")
    .onDelete(OnDelete.CASCADE)

  val createdAt by instant("created_at")
    .defaultNow()
    .immutable()

  val updatedAt by instant("updated_at")
    .defaultNow()
    .comment("When the chat last received a message. Chats are listed by it, newest first.")

  val documents by manyToMany<Asset>()
    .throughLink<AiChatDocument>(AiChatDocument::chat, AiChatDocument::asset)
    .comment("The documents the chat answers from.")

  val byUserAndUpdatedAt = index("ai_chat_user_id_updated_at_idx", user.fk, updatedAt)
}
