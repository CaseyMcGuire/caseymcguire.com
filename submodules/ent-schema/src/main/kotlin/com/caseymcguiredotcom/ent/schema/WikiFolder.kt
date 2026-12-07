package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete
import entkt.schema.OnUpdate

class WikiFolder : EntSchema(
  "wiki_folders",
  clientName = "wikiFolders",
  comment = "A folder in a wiki, holding pages and other folders.",
) {
  override val id = EntId.int()

  val name by string("name")
    .comment("The folder's display name. The root folder has a random UUID instead.")

  val displayOrder by string("display_order")
    .comment("Position among the parent folder's children, as a LexoRank string. Folders and pages share one ordering.")

  val wiki by belongsTo<Wiki>("wiki_id", constraintName = "fk_wiki_folders_wiki_id__id")
    .immutable()
    .onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)

  val parentFolder by belongsTo<WikiFolder>(
    "parent_folder_id",
    constraintName = "fk_wiki_folders_parent_folder_id__id",
  ).nullable()
    .onDelete(OnDelete.RESTRICT)
    .onUpdate(OnUpdate.RESTRICT)
    .comment("The folder this one sits in. Null only for the root folder.")

  val isRoot by bool("is_root")
    .default(false)
    .comment("Whether this is the wiki's root folder, the one whose children are the wiki's top-level items.")

  val byWikiAndId = index("wiki_folders_wiki_id_id_unique", wiki.fk, id)
    .unique()
  val rootByWiki = index("uq_wiki_root_folder", wiki.fk)
    .unique()
    .where("is_root = true")
}
