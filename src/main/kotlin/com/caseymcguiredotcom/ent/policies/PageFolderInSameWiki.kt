package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiPageWriteCandidate
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class PageFolderInSameWiki : ValidationRule<ReadOnlyEntClient, WikiPageWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiPageWriteCandidate,
  ): ValidationDecision {
    val folder = context.client.wikiFolders
      .findById(context.readViewerContext, item.parentFolderId)
      .getOrThrow()
      ?: return ValidationDecision.Invalid("Folder ${item.parentFolderId} not found", field = "parentFolderId")

    if (folder.wikiId != item.wikiId) {
      return ValidationDecision.Invalid(
        "Folder ${item.parentFolderId} does not belong to wiki ${item.wikiId}",
        field = "parentFolderId",
      )
    }
    return ValidationDecision.Valid
  }
}
