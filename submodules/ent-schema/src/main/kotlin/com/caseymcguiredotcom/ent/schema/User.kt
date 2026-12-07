package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema

enum class Role { ADMIN }

class User : EntSchema(
  "users",
  clientName = "users",
  comment = "An account that can sign in to the site.",
) {
  override val id = EntId.int()

  val role by enum<Role>("role")
    .nullable()
    .comment("The user's role, or null for an ordinary user.")

  val password by string("password")
    .sensitive()
    .comment("BCrypt hash of the user's password.")

  val email by string("email")
    .uniqueIndex()
    .comment("The user's email address, which is also their sign-in username.")
}
