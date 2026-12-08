package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiFolderUpdateRuleInput
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

private const val MAX_FOLDER_DEPTH = 3
private const val MAX_LEVELS_TO_COUNT = 100

@Component
class MovedFolderWithinDepthLimit : ValidationRule<ReadOnlyEntClient, WikiFolderUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderUpdateRuleInput,
  ): ValidationDecision {
    val destinationFolderId = item.candidate.parentFolderId
    if (destinationFolderId == null || destinationFolderId == item.before.parentFolderId || item.before.isRoot) {
      return ValidationDecision.Valid
    }

    val depthOfDestination = fetchDepth(context, destinationFolderId)
    val heightOfMovedFolder = fetchHeight(context, item.before.id)
    if (depthOfDestination + heightOfMovedFolder > MAX_FOLDER_DEPTH) {
      return ValidationDecision.Invalid(
        "Folders can be nested at most $MAX_FOLDER_DEPTH deep",
        field = "parentFolderId",
      )
    }

    return ValidationDecision.Valid
  }

  private fun fetchDepth(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Int {
    var depth = 0
    var currentFolderId: Int? = folderId

    while (currentFolderId != null) {
      check(depth < MAX_LEVELS_TO_COUNT) {
        "Folder $folderId is more than $MAX_LEVELS_TO_COUNT folders below its root"
      }

      depth++
      currentFolderId = fetchParentFolderId(context, currentFolderId)
    }

    return depth
  }

  private fun fetchParentFolderId(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Int? {
    val folder = context.client.wikiFolders
      .findById(context.readViewerContext, folderId)
      .getOrThrow()

    return folder?.parentFolderId
  }

  private fun fetchHeight(context: ValidationRuleContext<ReadOnlyEntClient>, folderId: Int): Int {
    var height = 0
    var levelFolderIds = listOf(folderId)

    while (levelFolderIds.isNotEmpty()) {
      check(height < MAX_LEVELS_TO_COUNT) {
        "Folder $folderId has more than $MAX_LEVELS_TO_COUNT levels of folders in it"
      }

      height++
      levelFolderIds = fetchChildFolderIds(context, levelFolderIds)
    }

    return height
  }

  private fun fetchChildFolderIds(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    parentFolderIds: List<Int>,
  ): List<Int> {
    return context.client.wikiFolders
      .query {
        where(WikiFolder.parentFolderId `in` parentFolderIds)
      }
      .all(context.readViewerContext)
      .getOrThrow()
      .map { it.id }
  }
}
