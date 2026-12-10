package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiPolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class WikiPolicy(
  private val requireAdminViewer: RequireAdminViewer,
  private val allowAiAgentViewer: AllowAiAgentViewer,
  private val uniqueWikiName: UniqueWikiName,
) : EntityPolicy<Wiki, WikiPolicyScope> {
  override fun configure(scope: WikiPolicyScope) = scope.run {
    privacy {
      load(allowAll)
      create(allowAiAgentViewer, requireAdminViewer)
    }
    validation {
      create(uniqueWikiName)
    }
  }
}
