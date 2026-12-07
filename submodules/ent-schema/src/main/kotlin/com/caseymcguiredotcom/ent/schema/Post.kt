package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema

class Post : EntSchema(
  "posts",
  clientName = "posts",
  comment = "A blog post.",
) {
  override val id = EntId.int()

  val user by belongsTo<User>("user_id", constraintName = "fk_id")

  val title by string("title")
    .nullable()

  val contents by string("contents")
    .nullable()
    .comment("The body of the post, as Markdown.")

  val publishedDate by date("published_date")
}
