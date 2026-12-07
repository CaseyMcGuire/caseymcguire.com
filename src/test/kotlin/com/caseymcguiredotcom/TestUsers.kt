package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import generated.jooq.tables.pojos.UsersTableRow
import models.UserDetailsImpl
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID
import models.User as SessionUser

class TestUsers(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test user setup")

  fun createUser(role: Role?): User {
    return entClient.users
      .create(
        password = "hashed-password",
        email = "user-${UUID.randomUUID()}@example.com",
      ) {
        this.role = role
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun logInAs(user: User, sessionRole: Role? = user.role) {
    val principal = UserDetailsImpl(
      SessionUser(
        UsersTableRow(
          id = user.id,
          role = sessionRole?.name,
          password = user.password,
          email = user.email,
        )
      )
    )
    SecurityContextHolder.getContext().authentication =
      UsernamePasswordAuthenticationToken(principal, null, principal.authorities)
  }
}
