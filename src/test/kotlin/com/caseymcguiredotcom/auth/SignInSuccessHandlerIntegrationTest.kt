package com.caseymcguiredotcom.auth

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestSavedRequests
import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.TestingAuthenticationToken
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse

class SignInSuccessHandlerIntegrationTest @Autowired constructor(
  private val signInSuccessHandler: SignInSuccessHandler,
  routerFunctions: List<RouterFunction<ServerResponse>>,
) : AbstractIntegrationTest() {

  private val testSavedRequests = TestSavedRequests(routerFunctions)

  @Test
  fun `sends the visitor back to the page they were refused`() {
    val savedRequest = testSavedRequests.fetchSavedRequestFor("/posts/12/edit")

    assertThat(signInWith(savedRequest)).isEqualTo("/posts/12/edit")
  }

  @Test
  fun `sends the visitor home when no page was saved`() {
    assertThat(signInWith(savedRequest = null)).isEqualTo("/")
  }

  @Test
  fun `sends the visitor home when the saved page is not one of the site's routes`() {
    assertThat(signInWith("https://example.com/")).isEqualTo("/")
    assertThat(signInWith("applicationId=casey_mcguire&routeId=NoSuchRoute")).isEqualTo("/")
  }

  private fun signInWith(savedRequest: String?): String? {
    val request = MockHttpServletRequest()
    if (savedRequest != null) {
      request.setParameter(RouteRequestEvaluator.SAVED_REQUEST_PARAMETER, savedRequest)
    }
    val response = MockHttpServletResponse()

    signInSuccessHandler.onAuthenticationSuccess(request, response, TestingAuthenticationToken("user", "password"))

    return response.redirectedUrl
  }
}
