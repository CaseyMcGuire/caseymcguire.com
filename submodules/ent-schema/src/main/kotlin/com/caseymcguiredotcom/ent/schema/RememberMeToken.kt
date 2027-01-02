package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class RememberMeToken : EntSchema(
  "remember_me_token",
  clientName = "rememberMeTokens",
  comment = "A sign-in that a browser's remember-me cookie can resume after its session has ended.",
) {
  override val id = EntId.long()

  val series by string("series")
    .uniqueIndex()
    .comment("The random identifier of one remembered sign-in. It stays the same for as long as that sign-in lasts.")

  val tokenValue by string("token_value")
    .sensitive()
    .comment("The random value the cookie must present with the series. It is replaced each time the cookie is used.")

  val user by belongsTo<User>("user_id", constraintName = "fk_remember_me_token_user_id__id")
    .onDelete(OnDelete.CASCADE)

  val lastUsedAt by instant("last_used_at")
    .comment("When the cookie last signed the user in, or when it was issued if it has not been used.")

  val byUser = index("remember_me_token_user_id_idx", user.fk)
}
