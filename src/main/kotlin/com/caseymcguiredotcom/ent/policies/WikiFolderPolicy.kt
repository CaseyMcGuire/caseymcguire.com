package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiFolderPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class WikiFolderPolicy(
  private val rootParentConsistency: RootParentConsistency,
) : EntityPolicy<WikiFolder, WikiFolderPolicyScope> {
  override fun configure(scope: WikiFolderPolicyScope) = scope.run {
    validation {
      create(rootParentConsistency)
      updateDerivesFromCreate()
    }
  }
}
