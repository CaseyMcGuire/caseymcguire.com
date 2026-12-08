package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.result.EntConstraintViolationException
import models.UserDetailsImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder

class UserServiceIntegrationTest @Autowired constructor(
  private val userService: UserService,
  private val authenticationManager: AuthenticationManager,
  private val passwordEncoder: PasswordEncoder,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `an anonymous viewer can register and gets no role`() {
    val email = testUsers.generateEmail()

    val registered = userService.registerUser(email, "a password")

    assertThat(registered).isTrue()
    assertThat(findRegisteredUser(email).role).isNull()
  }

  @Test
  fun `stores a hash of the password instead of the password`() {
    val email = testUsers.generateEmail()

    userService.registerUser(email, "a password")

    val storedPassword = findRegisteredUser(email).password
    assertThat(storedPassword).isNotEqualTo("a password")
    assertThat(passwordEncoder.matches("a password", storedPassword)).isTrue()
  }

  @Test
  fun `a registered user can sign in with their password`() {
    val email = testUsers.generateEmail()
    userService.registerUser(email, "a password")

    val authentication = authenticationManager.authenticate(
      UsernamePasswordAuthenticationToken.unauthenticated(email, "a password")
    )

    val signedInUser = authentication.principal as UserDetailsImpl
    assertThat(signedInUser.userId).isEqualTo(findRegisteredUser(email).id)
  }

  @Test
  fun `a registered user cannot sign in with another password`() {
    val email = testUsers.generateEmail()
    userService.registerUser(email, "a password")

    assertThatThrownBy {
      authenticationManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(email, "another password")
      )
    }.isInstanceOf(BadCredentialsException::class.java)
  }

  @Test
  fun `a signed-in user who is not an admin cannot register another user`() {
    testUsers.logInAs(testUsers.createUser(role = null))
    val email = testUsers.generateEmail()

    val registered = userService.registerUser(email, "a password")

    assertThat(registered).isFalse()
    assertThat(testUsers.findUserByEmail(email)).isNull()
  }

  @Test
  fun `a signed-in admin can register another user`() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))
    val email = testUsers.generateEmail()

    val registered = userService.registerUser(email, "a password")

    assertThat(registered).isTrue()
    assertThat(findRegisteredUser(email).role).isNull()
  }

  @Test
  fun `an admin demoted after signing in cannot register another user`() {
    testUsers.logInAs(testUsers.createUser(role = null), sessionRole = Role.ADMIN)
    val email = testUsers.generateEmail()

    val registered = userService.registerUser(email, "a password")

    assertThat(registered).isFalse()
    assertThat(testUsers.findUserByEmail(email)).isNull()
  }

  @Test
  fun `fails for an email that is already registered`() {
    val existingUser = testUsers.createUser(role = null)

    assertThatThrownBy { userService.registerUser(existingUser.email, "a password") }
      .isInstanceOf(EntConstraintViolationException::class.java)
  }

  private fun findRegisteredUser(email: String): User {
    return checkNotNull(testUsers.findUserByEmail(email)) { "No user was registered with $email" }
  }
}
