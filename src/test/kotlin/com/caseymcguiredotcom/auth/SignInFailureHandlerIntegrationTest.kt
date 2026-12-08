package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestSavedRequests
import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import com.sparouting.runtime.evaluation.SavedRequestResolver
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse

class SignInFailureHandlerIntegrationTest @Autowired constructor(
  private val signInFailureHandler: SignInFailureHandler,
  private val savedRequests: SavedRequestResolver,
  routerFunctions: List<RouterFunction<ServerResponse>>,
) : AbstractIntegrationTest() {

  private val testSavedRequests = TestSavedRequests(routerFunctions)

  @Test
  fun `returns to the login page with the error and keeps the page that was saved`() {
    val savedRequest = testSavedRequests.fetchSavedRequestFor("/posts/12/edit")

    val loginUrl = failSignInWith(savedRequest)

    assertThat(loginUrl).startsWith("/login?error=invalid_credentials&")
    assertThat(savedRequests.resolve(TestSavedRequests.readSavedRequest(loginUrl))).isEqualTo("/posts/12/edit")
  }

  @Test
  fun `returns to the login page with only the error when no page was saved`() {
    assertThat(failSignInWith(savedRequest = null)).isEqualTo("/login?error=invalid_credentials")
  }

  @Test
  fun `drops a saved page that is not one of the site's routes`() {
    assertThat(failSignInWith("https://example.com/")).isEqualTo("/login?error=invalid_credentials")
  }

  private fun failSignInWith(savedRequest: String?): String? {
    val request = MockHttpServletRequest()
    if (savedRequest != null) {
      request.setParameter(RouteRequestEvaluator.SAVED_REQUEST_PARAMETER, savedRequest)
    }
    val response = MockHttpServletResponse()

    signInFailureHandler.onAuthenticationFailure(request, response, BadCredentialsException("wrong password"))

    return response.redirectedUrl
  }
}
