package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiFolderPolicyScope
import entkt.runtime.privacy.EntityPolicy
import entkt.runtime.privacy.allowAll
import org.springframework.stereotype.Component

@Component
class WikiFolderPolicy(
  private val requireAdminViewer: RequireAdminViewer,
  private val allowAiAgentViewer: AllowAiAgentViewer,
  private val rootParentConsistency: RootParentConsistency,
  private val parentFolderInSameWiki: ParentFolderInSameWiki,
  private val movedFolderStaysOutOfItsSubtree: MovedFolderStaysOutOfItsSubtree,
  private val movedFolderWithinDepthLimit: MovedFolderWithinDepthLimit,
  private val deletedFolderIsNotRoot: DeletedFolderIsNotRoot,
  private val deletedFolderIsEmpty: DeletedFolderIsEmpty,
) : EntityPolicy<WikiFolder, WikiFolderPolicyScope> {
  override fun configure(scope: WikiFolderPolicyScope) = scope.run {
    privacy {
      load(allowAll)
      create(allowAiAgentViewer, requireAdminViewer)
      update(allowAiAgentViewer, requireAdminViewer)
      delete(allowAiAgentViewer, requireAdminViewer)
    }
    validation {
      create(rootParentConsistency, parentFolderInSameWiki)
      updateDerivesFromCreate()
      update(movedFolderStaysOutOfItsSubtree, movedFolderWithinDepthLimit)
      delete(deletedFolderIsNotRoot, deletedFolderIsEmpty)
    }
  }
}
