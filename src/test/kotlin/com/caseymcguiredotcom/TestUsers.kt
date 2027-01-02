package com.caseymcguiredotcom

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import models.UserDetailsImpl
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID
import org.springframework.stereotype.Component

@Component
class TestUsers(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test user setup")

  val anonymousViewerContext: ViewerContext<AppViewer> = ViewerContext.AsViewer(AppViewer.Anonymous)

  val aiAgentViewerContext: ViewerContext<AppViewer> = ViewerContext.AsViewer(AppViewer.AiAgent)

  fun generateEmail(): String {
    return "user-${UUID.randomUUID()}@example.com"
  }

  fun createUser(role: Role?, hashedPassword: String = "hashed-password"): User {
    return entClient.users
      .create(
        password = hashedPassword,
        email = generateEmail(),
      ) {
        this.role = role
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun findUserByEmail(email: String): User? {
    return entClient.users.indexes
      .email(email)
      .find(setupContext)
      .getOrThrow()
  }

  fun viewerContextFor(user: User): ViewerContext<AppViewer> {
    return ViewerContext.AsViewer(AppViewer.LoggedIn(user.id))
  }

  fun changeRole(user: User, role: Role?) {
    entClient.users
      .update(user.id) {
        this.role = role
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun logInAsAdmin(): User {
    val admin = createUser(role = Role.ADMIN)
    logInAs(admin)

    return admin
  }

  fun logInAs(user: User) {
    val principal = UserDetailsImpl.fromUser(user)

    SecurityContextHolder.getContext().authentication =
      UsernamePasswordAuthenticationToken(principal, null, principal.authorities)
  }
}
