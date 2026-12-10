package com.caseymcguiredotcom.auth

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder

class AiAgentTokenFilterTest {

  @AfterEach
  fun clearAuthentication() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `the expected bearer token authenticates the request as the AI agent`() {
    assertThat(authenticationAfter(expectedToken = "secret", authorization = "Bearer secret"))
      .isInstanceOf(AiAgentAuthentication::class.java)
  }

  @Test
  fun `a different token leaves the request unauthenticated`() {
    assertThat(authenticationAfter(expectedToken = "secret", authorization = "Bearer secrets")).isNull()
    assertThat(authenticationAfter(expectedToken = "secret", authorization = "Bearer ")).isNull()
  }

  @Test
  fun `a token sent without the bearer scheme leaves the request unauthenticated`() {
    assertThat(authenticationAfter(expectedToken = "secret", authorization = "secret")).isNull()
    assertThat(authenticationAfter(expectedToken = "secret", authorization = "Basic secret")).isNull()
  }

  @Test
  fun `a request without the header is left unauthenticated`() {
    assertThat(authenticationAfter(expectedToken = "secret", authorization = null)).isNull()
  }

  @Test
  fun `no request is authenticated while no token is configured`() {
    assertThat(authenticationAfter(expectedToken = "", authorization = "Bearer ")).isNull()
    assertThat(authenticationAfter(expectedToken = " ", authorization = "Bearer  ")).isNull()
  }

  private fun authenticationAfter(expectedToken: String, authorization: String?): Authentication? {
    val request = MockHttpServletRequest()
    if (authorization != null) {
      request.addHeader(HttpHeaders.AUTHORIZATION, authorization)
    }
    var authentication: Authentication? = null

    AiAgentTokenFilter(expectedToken).doFilter(request, MockHttpServletResponse()) { _, _ ->
      authentication = SecurityContextHolder.getContext().authentication
    }

    return authentication
  }
}
