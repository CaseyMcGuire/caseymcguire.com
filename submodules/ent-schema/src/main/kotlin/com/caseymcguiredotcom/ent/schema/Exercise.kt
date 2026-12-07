package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema

class Exercise : EntSchema(
  "exercise",
  clientName = "exercises",
  comment = "A named exercise that workout sets refer to.",
) {
  override val id = EntId.int()

  val name by string("name")
}
