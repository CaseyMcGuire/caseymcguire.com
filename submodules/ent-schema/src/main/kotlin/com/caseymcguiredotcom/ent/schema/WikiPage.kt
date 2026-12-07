package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete
import entkt.schema.OnUpdate

class WikiPage : EntSchema(
  "wiki_pages",
  clientName = "wikiPages",
  comment = "A page in a wiki.",
) {
  override val id = EntId.int()

  val wiki by belongsTo<Wiki>("wiki_id", constraintName = "fk_wiki_pages_wiki_id__id")
    .immutable()
    .onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)
    .comment("The wiki the page belongs to, always the same wiki as its parent folder.")

  val parentFolder by belongsTo<WikiFolder>(
    "parent_folder_fk_id",
    constraintName = "fk_wiki_pages_parent_folder_fk_id__id",
  ).onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)
    .comment("The folder the page sits in. Top-level pages sit in the wiki's root folder.")

  val name by string("name")

  val content by string("content")
    .comment("The body of the page, as Markdown.")

  val displayOrder by string("display_order")
    .comment("Position among the parent folder's children, as a LexoRank string. Folders and pages share one ordering.")

  val createdAt by instant("created_at")
    .immutable()

  val updatedAt by instant("updated_at")
}
