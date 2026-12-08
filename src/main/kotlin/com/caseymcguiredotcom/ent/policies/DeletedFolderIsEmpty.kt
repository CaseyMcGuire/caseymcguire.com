package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiFolderDeleteRuleInput
import com.caseymcguiredotcom.ent.WikiPage
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class DeletedFolderIsEmpty : ValidationRule<ReadOnlyEntClient, WikiFolderDeleteRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderDeleteRuleInput,
  ): ValidationDecision {
    val folderId = item.entity.id
    if (hasChildFolder(context, folderId) || hasPage(context, folderId)) {
      return ValidationDecision.Invalid("A folder that still has pages or folders in it cannot be deleted")
    }
    return ValidationDecision.Valid
  }

  private fun hasChildFolder(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Boolean {
    val childFolder = context.client.wikiFolders
      .query {
        where(WikiFolder.parentFolderId eq folderId)
      }
      .firstOrNull(context.readViewerContext)
      .getOrThrow()
    return childFolder != null
  }

  private fun hasPage(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Boolean {
    val page = context.client.wikiPages
      .query {
        where(WikiPage.parentFolderId eq folderId)
      }
      .firstOrNull(context.readViewerContext)
      .getOrThrow()
    return page != null
  }
}
