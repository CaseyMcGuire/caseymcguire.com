package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class DocumentMetadata : EntSchema(
  tableName = "document_metadata",
  clientName = "documentMetadata",
  comment = "What is known about an asset that is a document, such as a book. An asset uploaded to the Library has exactly one.",
) {
  override val id = EntId.long()

  val asset by belongsTo<Asset>("asset_id")
    .onDelete(OnDelete.CASCADE)
    .immutable()
    .uniqueIndex()
    .inverse(Asset::metadata)
    .comment("The uploaded file these facts describe.")

  val displayName by string("display_name")
    .comment("The name shown for the document. It starts as the uploaded file's name and can be changed.")

  val tableOfContents by json<List<TableOfContentsEntry>>("table_of_contents")
    .nullable()
    .comment("The document's table of contents, in reading order. Null until the file has been read for one; empty when it has none.")
}
