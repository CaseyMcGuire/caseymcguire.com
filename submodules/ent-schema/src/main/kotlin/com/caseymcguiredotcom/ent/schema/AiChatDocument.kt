package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class AiChatDocument : EntSchema(
  "ai_chat_document",
  clientName = "aiChatDocuments",
  comment = "Links an AI chat to a document it answers from.",
) {
  override val id = EntId.long()

  val chat by belongsTo<AiChat>("chat_id", constraintName = "fk_ai_chat_document_chat_id__id")
    .onDelete(OnDelete.CASCADE)

  val asset by belongsTo<Asset>("asset_id", constraintName = "fk_ai_chat_document_asset_id__id")
    .onDelete(OnDelete.CASCADE)

  val byChatAndAsset = index("ai_chat_document_chat_id_asset_id_idx", chat.fk, asset.fk)
    .unique()

  val byAsset = index("ai_chat_document_asset_id_idx", asset.fk)
}
