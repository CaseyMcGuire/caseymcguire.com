package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import entkt.runtime.privacy.ViewerContext
import models.UserDetailsImpl
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailsServiceImpl(
  private val entClient: EntClient,
) : UserDetailsService {

  @Throws(UsernameNotFoundException::class)
  override fun loadUserByUsername(email: String): UserDetails {
    val user = findUserByEmail(email)
    if (user != null) {
      return UserDetailsImpl.fromUser(user)
    }
    throw UsernameNotFoundException("User with given email not found")
  }

  private fun findUserByEmail(email: String): User? {
    return entClient.users.indexes
      .email(email)
      .find(ViewerContext.privacyBypass_DANGEROUS("sign-in lookup"))
      .getOrThrow()
  }

}
