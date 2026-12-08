package com.caseymcguiredotcom.auth

import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import com.sparouting.runtime.evaluation.SavedRequestResolver
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component

@Component
class SignInSuccessHandler(
  private val savedRequests: SavedRequestResolver,
) : AuthenticationSuccessHandler {

  companion object {
    private const val HOME_URL = "/"
  }

  override fun onAuthenticationSuccess(
    request: HttpServletRequest,
    response: HttpServletResponse,
    authentication: Authentication,
  ) {
    val savedRequest = request.getParameter(RouteRequestEvaluator.SAVED_REQUEST_PARAMETER)
    val destinationUrl = savedRequests.resolve(savedRequest) ?: HOME_URL

    response.sendRedirect(destinationUrl)
  }
}
