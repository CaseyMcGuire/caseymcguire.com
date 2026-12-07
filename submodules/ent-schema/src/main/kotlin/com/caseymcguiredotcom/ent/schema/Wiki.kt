package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema

class Wiki : EntSchema(
  "wikis",
  clientName = "wikis",
  comment = "A wiki: a named collection of pages arranged in folders.",
) {
  override val id = EntId.int()

  val name by string("name")
    .uniqueIndex()

  val createdAt by instant("created_at")
    .defaultNow()
    .immutable()
}
