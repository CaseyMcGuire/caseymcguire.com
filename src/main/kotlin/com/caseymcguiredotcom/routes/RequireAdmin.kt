package com.caseymcguiredotcom.routes

import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireRoutes
import com.caseymcguiredotcom.services.SessionService
import com.sparouting.contract.AccessDecision
import org.springframework.stereotype.Component

@Component
class RequireAdmin(
  private val sessionService: SessionService
) {
  fun evaluate(): AccessDecision {
    val userId = sessionService.getLoggedInUserId()
    return when {
      userId == null -> AccessDecision.Denied(CaseyMcGuireRoutes.Login(), saveRequest = true)
      !sessionService.isLoggedInUserAdmin() -> AccessDecision.Denied(CaseyMcGuireRoutes.NotFound())
      else -> AccessDecision.Allowed
    }
  }
}
