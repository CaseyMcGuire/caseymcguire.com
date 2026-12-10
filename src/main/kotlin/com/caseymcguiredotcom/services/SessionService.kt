package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.auth.AiAgentAuthentication
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import entkt.runtime.privacy.ViewerContext
import models.UserDetailsImpl
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class SessionService(
  private val entClient: EntClient,
) {
  fun getLoggedInUserId(): Int? {
    val authentication = SecurityContextHolder.getContext().authentication
    if (authentication == null || authentication is AnonymousAuthenticationToken) {
      return null
    }
    return when (val principal = authentication.principal) {
      is UserDetailsImpl -> principal.userId
      else -> null
    }
  }

  fun getViewerContext(): ViewerContext<AppViewer> {
    val authentication = SecurityContextHolder.getContext().authentication
    val userId = getLoggedInUserId()

    val viewer = when {
      authentication is AiAgentAuthentication -> AppViewer.AiAgent
      userId != null -> AppViewer.LoggedIn(userId)
      else -> AppViewer.Anonymous
    }

    return ViewerContext.AsViewer(viewer)
  }

  fun findLoggedInUser(): User? {
    val userId = getLoggedInUserId() ?: return null
    return entClient.users
      .findById(getViewerContext(), userId)
      .getOrThrow()
  }

  fun isLoggedInUserAdmin(): Boolean {
    return findLoggedInUser()?.role == Role.ADMIN
  }

  fun requireAdmin(): User {
    val user = findLoggedInUser() ?: throw UserNotLoggedInException()
    if (user.role != Role.ADMIN) {
      throw PermissionDeniedException("Admin access required")
    }
    return user
  }
}
