package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolderWriteCandidate
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class ParentFolderInSameWiki : ValidationRule<ReadOnlyEntClient, WikiFolderWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderWriteCandidate,
  ): ValidationDecision {
    val parentFolderId = item.parentFolderId
      ?: return ValidationDecision.Valid
    val parentFolder = context.client.wikiFolders
      .findById(context.readViewerContext, parentFolderId)
      .getOrThrow()
      ?: return ValidationDecision.Invalid("Folder $parentFolderId not found", field = "parentFolderId")
    if (parentFolder.wikiId != item.wikiId) {
      return ValidationDecision.Invalid(
        "Folder $parentFolderId does not belong to wiki ${item.wikiId}",
        field = "parentFolderId",
      )
    }
    return ValidationDecision.Valid
  }
}
