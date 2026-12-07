package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete
import entkt.schema.OnUpdate

class WikiUser : EntSchema(
  "wiki_users",
  clientName = "wikiUsers",
  comment = "Links a user to a wiki. The application does not use it yet.",
) {
  override val id = EntId.int()

  val user by belongsTo<User>("user_id", constraintName = "fk_wiki_users_user_id__id")
    .onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)

  val wiki by belongsTo<Wiki>("wiki_id", constraintName = "fk_wiki_users_wiki_id__id")
    .onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)

  val byUserAndWiki = index("wiki_users_user_id_wiki_id_unique", user.fk, wiki.fk)
    .unique()
}
