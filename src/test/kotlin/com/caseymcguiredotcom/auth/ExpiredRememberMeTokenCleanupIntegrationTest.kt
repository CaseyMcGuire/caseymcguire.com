package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.web.authentication.rememberme.PersistentRememberMeToken
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID

class ExpiredRememberMeTokenCleanupIntegrationTest @Autowired constructor(
  private val expiredRememberMeTokenCleanup: ExpiredRememberMeTokenCleanup,
  private val rememberMeTokenRepository: RememberMeTokenRepository,
  private val testUsers: TestUsers,
) : AbstractIntegrationTest() {

  @Test
  fun `a token unused for longer than its lifetime is deleted`() {
    val lastUsedTooLongAgo = Instant.now().minus(RememberMeTokenRepository.TOKEN_LIFETIME).minus(Duration.ofMinutes(1))
    val series = createTokenLastUsedAt(lastUsedTooLongAgo)

    expiredRememberMeTokenCleanup.deleteExpiredTokens()

    assertThat(rememberMeTokenRepository.getTokenForSeries(series)).isNull()
  }

  @Test
  fun `a token used within its lifetime is kept`() {
    val lastUsedRecently = Instant.now().minus(RememberMeTokenRepository.TOKEN_LIFETIME).plus(Duration.ofMinutes(1))
    val series = createTokenLastUsedAt(lastUsedRecently)

    expiredRememberMeTokenCleanup.deleteExpiredTokens()

    assertThat(rememberMeTokenRepository.getTokenForSeries(series)).isNotNull()
  }

  private fun createTokenLastUsedAt(lastUsedAt: Instant): String {
    val user = testUsers.createUser(role = null)
    val series = UUID.randomUUID().toString()

    rememberMeTokenRepository.createNewToken(
      PersistentRememberMeToken(user.email, series, UUID.randomUUID().toString(), Date.from(lastUsedAt))
    )

    return series
  }
}
