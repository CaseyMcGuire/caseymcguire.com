package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import models.UserDetailsImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.userdetails.UsernameNotFoundException

class UserDetailsServiceImplIntegrationTest @Autowired constructor(
  private val userDetailsService: UserDetailsServiceImpl,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @Test
  fun `loads the user with the given email while nobody is signed in`() {
    val user = testUsers.createUser(role = null)

    val userDetails = userDetailsService.loadUserByUsername(user.email)

    assertThat(userDetails.username).isEqualTo(user.email)
    assertThat(userDetails.password).isEqualTo(user.password)
    assertThat((userDetails as UserDetailsImpl).userId).isEqualTo(user.id)
  }

  @Test
  fun `gives an admin the admin authority`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val userDetails = userDetailsService.loadUserByUsername(admin.email)

    assertThat(userDetails.authorities.map { it.authority }).containsExactly("ROLE_ADMIN")
  }

  @Test
  fun `gives a user with no role no authorities`() {
    val user = testUsers.createUser(role = null)

    val userDetails = userDetailsService.loadUserByUsername(user.email)

    assertThat(userDetails.authorities).isEmpty()
  }

  @Test
  fun `throws when no user has the email`() {
    val unknownEmail = testUsers.generateEmail()

    assertThatThrownBy { userDetailsService.loadUserByUsername(unknownEmail) }
      .isInstanceOf(UsernameNotFoundException::class.java)
  }
}
