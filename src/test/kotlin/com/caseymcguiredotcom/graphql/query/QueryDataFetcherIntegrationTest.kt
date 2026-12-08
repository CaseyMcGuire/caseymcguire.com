package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder

class QueryDataFetcherIntegrationTest @Autowired constructor(
  private val queryDataFetcher: QueryDataFetcher,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `the current user is null for an anonymous viewer`() {
    assertThat(queryDataFetcher.getCurrentUser()).isNull()
  }

  @Test
  fun `the current user is an admin once promoted, without signing in again`() {
    val promotedUser = testUsers.createUser(role = Role.ADMIN)
    testUsers.logInAs(promotedUser, sessionRole = null)

    val currentUser = queryDataFetcher.getCurrentUser()

    assertThat(currentUser?.id).isEqualTo(promotedUser.id)
    assertThat(currentUser?.email).isEqualTo(promotedUser.email)
    assertThat(currentUser?.isAdmin).isTrue()
  }

  @Test
  fun `the current user stops being an admin once demoted, without signing in again`() {
    testUsers.logInAs(testUsers.createUser(role = null), sessionRole = Role.ADMIN)

    assertThat(queryDataFetcher.getCurrentUser()?.isAdmin).isFalse()
  }

  @Test
  fun `register returns false for a signed-in user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(queryDataFetcher.register(testUsers.generateEmail(), "a password")).isFalse()
  }

  @Test
  fun `register returns true for an anonymous viewer`() {
    assertThat(queryDataFetcher.register(testUsers.generateEmail(), "a password")).isTrue()
  }
}
