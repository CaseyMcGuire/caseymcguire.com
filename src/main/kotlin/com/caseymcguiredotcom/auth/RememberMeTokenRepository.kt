package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.RememberMeToken
import com.caseymcguiredotcom.ent.User
import entkt.runtime.privacy.ViewerContext
import org.springframework.security.web.authentication.rememberme.PersistentRememberMeToken
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository
import org.springframework.stereotype.Component
import java.time.Duration
import java.util.Date

/**
 * Keeps Spring Security's remember-me tokens in the database, so that a browser stays signed in
 * after its session has ended or the app has restarted.
 */
@Component
class RememberMeTokenRepository(
  private val entClient: EntClient,
) : PersistentTokenRepository {
  companion object {
    /**
     * How long a browser stays signed in without being used. Each time its remember-me cookie
     * signs the user back in, the year starts again.
     */
    val TOKEN_LIFETIME: Duration = Duration.ofDays(365)
  }

  private val bypassContext = ViewerContext.privacyBypass_DANGEROUS("remember-me sign-in")

  override fun createNewToken(token: PersistentRememberMeToken) {
    val user = findUserByEmail(token.username)
      ?: error("No user has the email a remember-me token was issued for")

    entClient.rememberMeTokens
      .create(
        series = token.series,
        tokenValue = token.tokenValue,
        lastUsedAt = token.date.toInstant(),
        userId = user.id,
      )
      .save(bypassContext)
      .getOrThrow()
  }

  override fun updateToken(series: String, tokenValue: String, lastUsed: Date) {
    val token = entClient.rememberMeTokens.indexes
      .series(series)
      .find(bypassContext)
      .getOrThrow()
      ?: error("The remember-me token to replace no longer exists")

    entClient.rememberMeTokens
      .update(token.id) {
        this.tokenValue = tokenValue
        lastUsedAt = lastUsed.toInstant()
      }
      .save(bypassContext)
      .getOrThrow()
  }

  override fun getTokenForSeries(seriesId: String): PersistentRememberMeToken? {
    val token = entClient.rememberMeTokens.indexes
      .series(seriesId)
      .find(bypassContext)
      .getOrThrow() ?: return null

    val user = entClient.users
      .findById(bypassContext, token.userId)
      .getOrThrow() ?: return null

    return PersistentRememberMeToken(user.email, token.series, token.tokenValue, Date.from(token.lastUsedAt))
  }

  override fun removeUserTokens(username: String) {
    val user = findUserByEmail(username) ?: return

    entClient.rememberMeTokens
      .deleteMany(bypassContext, RememberMeToken.userId eq user.id)
      .getOrThrow()
  }

  private fun findUserByEmail(email: String): User? {
    return entClient.users.indexes
      .email(email)
      .find(bypassContext)
      .getOrThrow()
  }
}
