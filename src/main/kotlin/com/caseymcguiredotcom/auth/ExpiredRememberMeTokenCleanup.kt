package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.RememberMeToken
import entkt.runtime.privacy.ViewerContext
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.TimeUnit

/** Deletes remember-me tokens that have gone unused for so long that they can no longer sign anyone in. */
@Component
class ExpiredRememberMeTokenCleanup(
  private val entClient: EntClient,
) {
  companion object {
    private const val HOURS_BETWEEN_SWEEPS = 24L
  }

  private val cleanupContext: ViewerContext<AppViewer> =
    ViewerContext.privacyBypass_DANGEROUS("expired remember-me token cleanup")

  @Scheduled(fixedDelay = HOURS_BETWEEN_SWEEPS, initialDelay = 1, timeUnit = TimeUnit.HOURS)
  fun deleteExpiredTokens() {
    val lastUsedBefore = Instant.now().minus(RememberMeTokenRepository.TOKEN_LIFETIME)

    entClient.rememberMeTokens
      .deleteMany(cleanupContext, RememberMeToken.lastUsedAt lt lastUsedBefore)
      .getOrThrow()
  }
}
