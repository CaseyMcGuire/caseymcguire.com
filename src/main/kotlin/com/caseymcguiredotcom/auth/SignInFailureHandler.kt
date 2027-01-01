package com.caseymcguiredotcom.auth

import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import com.sparouting.runtime.evaluation.SavedRequestResolver
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.authentication.AuthenticationFailureHandler
import org.springframework.stereotype.Component
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Component
class SignInFailureHandler(
  private val savedRequests: SavedRequestResolver,
) : AuthenticationFailureHandler {

  companion object {
    /** Match the LoginError union in LoginPage.tsx — keep these codes in sync. */
    private const val INVALID_CREDENTIALS_URL = "/login?error=invalid_credentials"
  }

  override fun onAuthenticationFailure(
    request: HttpServletRequest,
    response: HttpServletResponse,
    exception: AuthenticationException,
  ) {
    val savedRequest = request.getParameter(RouteRequestEvaluator.SAVED_REQUEST_PARAMETER)

    response.sendRedirect(buildLoginUrl(savedRequest))
  }

  private fun buildLoginUrl(savedRequest: String?): String {
    if (savedRequests.resolve(savedRequest) == null) {
      return INVALID_CREDENTIALS_URL
    }

    val encodedSavedRequest = URLEncoder.encode(savedRequest, StandardCharsets.UTF_8)
    return "$INVALID_CREDENTIALS_URL&${RouteRequestEvaluator.SAVED_REQUEST_PARAMETER}=$encodedSavedRequest"
  }
}
