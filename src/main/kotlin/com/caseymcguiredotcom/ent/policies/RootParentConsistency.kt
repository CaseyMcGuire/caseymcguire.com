package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolderWriteCandidate
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class RootParentConsistency : ValidationRule<ReadOnlyEntClient, WikiFolderWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderWriteCandidate,
  ): ValidationDecision {
    val hasParent = item.parentFolderId != null
    return when {
      item.isRoot && hasParent ->
        ValidationDecision.Invalid("The root folder cannot have a parent folder", field = "parentFolderId")

      !item.isRoot && !hasParent ->
        ValidationDecision.Invalid("A folder that is not the root must have a parent folder", field = "parentFolderId")

      else -> ValidationDecision.Valid
    }
  }
}
