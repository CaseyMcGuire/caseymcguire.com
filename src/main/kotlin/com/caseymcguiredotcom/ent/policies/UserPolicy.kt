package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.UserPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class UserPolicy(
  private val allowOwnUser: AllowOwnUser,
  private val allowAnonymousRegistration: AllowAnonymousRegistration,
  private val requireAdminViewer: RequireAdminViewer,
) : EntityPolicy<User, UserPolicyScope> {
  override fun configure(scope: UserPolicyScope) = scope.run {
    privacy {
      load(allowOwnUser)
      create(allowAnonymousRegistration, requireAdminViewer)
    }
  }
}
