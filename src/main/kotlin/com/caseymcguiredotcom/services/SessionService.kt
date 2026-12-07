package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import entkt.runtime.privacy.ViewerContext
import models.User
import models.UserDetailsImpl
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service

@Service
class SessionService(
  private val entClient: EntClient,
) {
  fun getLoggedInUser(): User? {
    val authentication = SecurityContextHolder.getContext().authentication
    if (authentication == null || authentication is AnonymousAuthenticationToken) {
      return null
    }
    return when (val principal = authentication.principal) {
      is UserDetailsImpl -> principal.user
      else -> null
    }
  }

  fun getViewerContext(): ViewerContext<AppViewer> {
    val user = getLoggedInUser()
    if (user == null) {
      return ViewerContext.AsViewer(AppViewer.Anonymous)
    }
    return ViewerContext.AsViewer(AppViewer.LoggedIn(user.getId()))
  }

  fun isLoggedInUserAdmin(): Boolean {
    val loggedInUser = getLoggedInUser() ?: return false
    val storedUser = entClient.users
      .findById(getViewerContext(), loggedInUser.getId())
      .getOrThrow()
    return storedUser?.role == Role.ADMIN
  }

  fun requireLoggedInUser(): User =
    getLoggedInUser() ?: throw UserNotLoggedInException()

  fun requireAdmin(): User {
    val user = requireLoggedInUser()
    if (!isLoggedInUserAdmin()) {
      throw PermissionDeniedException("Admin access required")
    }
    return user
  }
}
