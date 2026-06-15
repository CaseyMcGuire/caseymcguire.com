package com.caseymcguiredotcom.repositories

import com.caseymcguiredotcom.AbstractIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID

/**
 * Example integration test. Proves the whole chain works end to end: the Spring
 * context boots against the disposable Postgres container, Flyway applies the real
 * migrations (the `users` table comes from V1__initial_setup.sql), and the jOOQ
 * [UserRepository] reads and writes against it.
 *
 * Emails are made unique per test because the container is shared across the JVM,
 * so the table is not guaranteed to be empty (see the note on AbstractIntegrationTest).
 */
class UserRepositoryIntegrationTest @Autowired constructor(
  private val userRepository: UserRepository,
) : AbstractIntegrationTest() {

  @Test
  fun `saves a user and reads it back`() {
    val email = "user-${UUID.randomUUID()}@example.com"

    userRepository.save(email, "hashed-password")

    val user = userRepository.findByUsername(email)
    assertThat(user).isNotNull
    assertThat(user!!.getEmail()).isEqualTo(email)
    assertThat(user.getPassWord()).isEqualTo("hashed-password")
  }

  @Test
  fun `returns null when no user matches`() {
    val unknownEmail = "missing-${UUID.randomUUID()}@example.com"

    assertThat(userRepository.findByUsername(unknownEmail)).isNull()
  }
}