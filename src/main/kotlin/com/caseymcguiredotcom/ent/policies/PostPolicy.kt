package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Post
import com.caseymcguiredotcom.ent.PostPolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class PostPolicy(
  private val requireAdminViewer: RequireAdminViewer,
) : EntityPolicy<Post, PostPolicyScope> {
  override fun configure(scope: PostPolicyScope) = scope.run {
    privacy {
      load(allowAll)
      create(requireAdminViewer)
      update(requireAdminViewer)
    }
  }
}
