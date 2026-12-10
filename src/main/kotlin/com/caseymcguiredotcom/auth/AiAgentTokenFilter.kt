package com.caseymcguiredotcom.auth

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter
import java.security.MessageDigest

class AiAgentTokenFilter(
  private val expectedToken: String,
) : OncePerRequestFilter() {
  companion object {
    private const val BEARER_PREFIX = "Bearer "
  }

  override fun doFilterInternal(
    request: HttpServletRequest,
    response: HttpServletResponse,
    filterChain: FilterChain,
  ) {
    if (hasExpectedToken(request)) {
      val context = SecurityContextHolder.createEmptyContext()
      context.authentication = AiAgentAuthentication()
      SecurityContextHolder.setContext(context)
    }

    filterChain.doFilter(request, response)
  }

  private fun hasExpectedToken(request: HttpServletRequest): Boolean {
    if (expectedToken.isBlank()) {
      return false
    }

    val header = request.getHeader(HttpHeaders.AUTHORIZATION)
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      return false
    }

    val presentedToken = header.removePrefix(BEARER_PREFIX)

    return MessageDigest.isEqual(presentedToken.toByteArray(), expectedToken.toByteArray())
  }
}
