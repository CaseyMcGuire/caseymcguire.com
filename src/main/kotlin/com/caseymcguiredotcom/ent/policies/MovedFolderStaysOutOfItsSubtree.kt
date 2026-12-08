package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolderUpdateRuleInput
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

private const val MAX_FOLDERS_TO_ROOT = 100

@Component
class MovedFolderStaysOutOfItsSubtree : ValidationRule<ReadOnlyEntClient, WikiFolderUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderUpdateRuleInput,
  ): ValidationDecision {
    val destinationFolderId = item.candidate.parentFolderId
    if (destinationFolderId == null || destinationFolderId == item.before.parentFolderId || item.before.isRoot) {
      return ValidationDecision.Valid
    }

    if (isAtOrBelow(context, destinationFolderId, item.before.id)) {
      return ValidationDecision.Invalid(
        "A folder cannot be moved into itself or into a folder inside it",
        field = "parentFolderId",
      )
    }

    return ValidationDecision.Valid
  }

  private fun isAtOrBelow(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    folderId: Int,
    ancestorFolderId: Int,
  ): Boolean {
    var currentFolderId: Int? = folderId

    repeat(MAX_FOLDERS_TO_ROOT) {
      val current = currentFolderId
        ?: return false
      if (current == ancestorFolderId) {
        return true
      }

      currentFolderId = fetchParentFolderId(context, current)
    }

    error("Folder $folderId is more than $MAX_FOLDERS_TO_ROOT folders below its root")
  }

  private fun fetchParentFolderId(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Int? {
    val folder = context.client.wikiFolders
      .findById(context.readViewerContext, folderId)
      .getOrThrow()

    return folder?.parentFolderId
  }
}
