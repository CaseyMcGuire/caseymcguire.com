package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.ent.WikiPagePolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class WikiPagePolicy(
  private val requireAdminViewer: RequireAdminViewer,
  private val allowAiAgentViewer: AllowAiAgentViewer,
  private val pageFolderInSameWiki: PageFolderInSameWiki,
) : EntityPolicy<WikiPage, WikiPagePolicyScope> {
  override fun configure(scope: WikiPagePolicyScope) = scope.run {
    privacy {
      load(allowAll)
      create(allowAiAgentViewer, requireAdminViewer)
      update(allowAiAgentViewer, requireAdminViewer)
      delete(allowAiAgentViewer, requireAdminViewer)
    }
    validation {
      create(pageFolderInSameWiki)
      updateDerivesFromCreate()
    }
  }
}
