package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.auth.AiAgentAuthentication
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import entkt.runtime.privacy.ViewerContext
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder

class SessionServiceIntegrationTest @Autowired constructor(
  private val sessionService: SessionService,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @Test
  fun `an anonymous viewer has no user`() {
    assertThat(sessionService.getLoggedInUserId()).isNull()
    assertThat(sessionService.findLoggedInUser()).isNull()
  }

  @Test
  fun `finds the stored user of the signed-in viewer`() {
    val user = testUsers.createUser(role = null)
    testUsers.logInAs(user)

    assertThat(sessionService.getLoggedInUserId()).isEqualTo(user.id)
    assertThat(sessionService.findLoggedInUser()).isEqualTo(user)
  }

  @Test
  fun `a request authenticated as the AI agent is viewed as the AI agent`() {
    SecurityContextHolder.getContext().authentication = AiAgentAuthentication()

    assertThat(sessionService.getViewerContext()).isEqualTo(ViewerContext.AsViewer(AppViewer.AiAgent))
    assertThat(sessionService.getLoggedInUserId()).isNull()
    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
  }

  @Test
  fun `an anonymous viewer is not an admin`() {
    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
    assertThatThrownBy { sessionService.requireAdmin() }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `a user whose stored role is admin is an admin`() {
    testUsers.logInAsAdmin()

    assertThat(sessionService.isLoggedInUserAdmin()).isTrue()
  }

  @Test
  fun `a user promoted after signing in becomes an admin without signing in again`() {
    val user = testUsers.createUser(role = null)
    testUsers.logInAs(user)

    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
    assertThatThrownBy { sessionService.requireAdmin() }
      .isInstanceOf(PermissionDeniedException::class.java)

    testUsers.changeRole(user, Role.ADMIN)

    assertThat(sessionService.isLoggedInUserAdmin()).isTrue()
    assertThat(sessionService.requireAdmin().id).isEqualTo(user.id)
  }

  @Test
  fun `an admin demoted after signing in stops being an admin without signing in again`() {
    val user = testUsers.logInAsAdmin()

    assertThat(sessionService.isLoggedInUserAdmin()).isTrue()
    assertThat(sessionService.requireAdmin().id).isEqualTo(user.id)

    testUsers.changeRole(user, null)

    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
    assertThatThrownBy { sessionService.requireAdmin() }
      .isInstanceOf(PermissionDeniedException::class.java)
  }
}
