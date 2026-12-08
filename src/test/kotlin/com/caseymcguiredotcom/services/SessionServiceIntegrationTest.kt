package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder

class SessionServiceIntegrationTest @Autowired constructor(
  private val sessionService: SessionService,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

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
  fun `an anonymous viewer is not an admin`() {
    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
    assertThatThrownBy { sessionService.requireAdmin() }
      .isInstanceOf(UserNotLoggedInException::class.java)
  }

  @Test
  fun `a user whose stored role is admin is an admin`() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))

    assertThat(sessionService.isLoggedInUserAdmin()).isTrue()
  }

  @Test
  fun `a user promoted after signing in is an admin`() {
    val promotedUser = testUsers.createUser(role = Role.ADMIN)
    testUsers.logInAs(promotedUser, sessionRole = null)

    assertThat(sessionService.isLoggedInUserAdmin()).isTrue()
    assertThat(sessionService.requireAdmin().id).isEqualTo(promotedUser.id)
  }

  @Test
  fun `a user demoted after signing in is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null), sessionRole = Role.ADMIN)

    assertThat(sessionService.isLoggedInUserAdmin()).isFalse()
    assertThatThrownBy { sessionService.requireAdmin() }
      .isInstanceOf(PermissionDeniedException::class.java)
  }
}
