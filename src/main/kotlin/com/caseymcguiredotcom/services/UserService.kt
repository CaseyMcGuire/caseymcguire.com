package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.ent.EntClient
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.MutationResult
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val passwordEncoder: PasswordEncoder
) {

  fun registerUser(email: String, password: String): Boolean {
    val hashedPassword = passwordEncoder.encode(password)
      ?: error("PasswordEncoder returned null for a non-null password")
    val saveResult = createUser(email, hashedPassword)
    if (wasRefused(saveResult)) {
      return false
    }
    saveResult.getOrThrow()
    return true
  }

  private fun createUser(email: String, hashedPassword: String): MutationResult<Unit> {
    return entClient.users
      .create(
        password = hashedPassword,
        email = email,
      )
      .save(sessionService.getViewerContext())
  }

  private fun wasRefused(saveResult: MutationResult<Unit>): Boolean {
    return saveResult is MutationResult.Failed && saveResult.exception is EntMutationPrivacyDeniedException
  }
}
