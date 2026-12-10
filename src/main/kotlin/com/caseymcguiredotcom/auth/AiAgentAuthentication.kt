package com.caseymcguiredotcom.auth

import org.springframework.security.authentication.AbstractAuthenticationToken

class AiAgentAuthentication : AbstractAuthenticationToken(emptyList()) {
  init {
    isAuthenticated = true
  }

  override fun getPrincipal(): Any {
    return "ai-agent"
  }

  override fun getCredentials(): Any? {
    return null
  }
}
