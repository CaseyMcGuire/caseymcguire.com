package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.mcp.McpToolException
import com.caseymcguiredotcom.mcp.wiki.results.WikiFolderSummaryToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiPageSummaryToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiSummaryToolResult
import com.caseymcguiredotcom.mcp.withAppExceptionsAsToolErrors
import com.caseymcguiredotcom.services.WikiService
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

@Component
class WikiWriteTools(
  private val wikiService: WikiService,
) {
  @McpTool(
    name = "create_wiki",
    description = "Create a new, empty wiki. The name must not be used by another wiki.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false),
  )
  fun createWiki(
    @McpToolParam(description = "The wiki's name.") name: String,
  ): WikiSummaryToolResult {
    val wiki = withAppExceptionsAsToolErrors { wikiService.createWiki(name) }

    return WikiSummaryToolResult(id = wiki.id, name = wiki.name)
  }

  @McpTool(
    name = "create_folder",
    description = "Create a folder in a wiki. It is added after the last item of its parent folder.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false),
  )
  fun createFolder(
    @McpToolParam(description = "The wiki's id, from list_wikis.") wikiId: Int,
    @McpToolParam(description = "The folder's name.") name: String,
    @McpToolParam(
      required = false,
      description = "The id of the folder to create it in, from get_wiki_tree. Omit to create it at the top level of the wiki.",
    )
    parentFolderId: Int?,
  ): WikiFolderSummaryToolResult {
    requireWikiExists(wikiId)

    val folder = withAppExceptionsAsToolErrors { wikiService.createWikiFolder(wikiId, name, parentFolderId) }

    return toFolderSummary(folder)
  }

  @McpTool(
    name = "create_page",
    description = "Create a page in a wiki. It is added after the last item of its parent folder.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false),
  )
  fun createPage(
    @McpToolParam(description = "The wiki's id, from list_wikis.") wikiId: Int,
    @McpToolParam(description = "The page's name.") name: String,
    @McpToolParam(required = false, description = "The page's content, as markdown. Omit to create an empty page.")
    content: String?,
    @McpToolParam(
      required = false,
      description = "The id of the folder to create it in, from get_wiki_tree. Omit to create it at the top level of the wiki.",
    )
    parentFolderId: Int?,
  ): WikiPageSummaryToolResult {
    requireWikiExists(wikiId)

    val page = withAppExceptionsAsToolErrors {
      wikiService.createWikiPage(wikiId, name, parentFolderId, content ?: "")
    }

    return toPageSummary(page)
  }

  @McpTool(
    name = "update_page",
    description = "Change a page's name, its content, or both. Content replaces the page's whole content; " +
      "to change one passage of a long page, use replace_text_in_page.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false, openWorldHint = false),
  )
  fun updatePage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: Int,
    @McpToolParam(required = false, description = "The page's new name. Omit to keep the name.") name: String?,
    @McpToolParam(required = false, description = "The page's new content, as markdown. Omit to keep the content.")
    content: String?,
  ): WikiPageSummaryToolResult {
    if (name == null && content == null) {
      throw McpToolException("Give a name, content, or both")
    }
    requirePageExists(pageId)

    val page = withAppExceptionsAsToolErrors { wikiService.updateWikiPage(pageId, name, content) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "replace_text_in_page",
    description = "Replace one passage of a page's content. oldText must match the content exactly, " +
      "including whitespace, and must occur exactly once; include enough surrounding text to make it unique.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false, openWorldHint = false),
  )
  fun replaceTextInPage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: Int,
    @McpToolParam(description = "The exact text to replace.") oldText: String,
    @McpToolParam(description = "The text to put in its place. Empty deletes oldText.") newText: String,
  ): WikiPageSummaryToolResult {
    val page = withAppExceptionsAsToolErrors { wikiService.replaceTextInWikiPage(pageId, oldText, newText) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "move_page",
    description = "Move a page to a folder, to a position among that folder's items, or both. " +
      "To reorder a page inside its folder, give that folder as destinationFolderId, " +
      "or omit it when the page is at the top level.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun movePage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: Int,
    @McpToolParam(
      required = false,
      description = "The id of the folder to move it to, from get_wiki_tree. Omit to move it to the top level of the wiki.",
    )
    destinationFolderId: Int?,
    @McpToolParam(
      required = false,
      description = "The place to give it among the destination's items, counted from 0 in the order get_wiki_tree " +
        "lists them and not counting the page itself: 0 puts it first. Omit to put it after the last item.",
    )
    position: Int?,
  ): WikiPageSummaryToolResult {
    val page = withAppExceptionsAsToolErrors { wikiService.movePageToPosition(pageId, destinationFolderId, position) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "move_folder",
    description = "Move a folder, with everything in it, to another folder, to a position among that folder's items, " +
      "or both. To reorder a folder inside its parent folder, give the parent as destinationFolderId, " +
      "or omit it when the folder is at the top level.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun moveFolder(
    @McpToolParam(description = "The folder's id, from get_wiki_tree.") folderId: Int,
    @McpToolParam(
      required = false,
      description = "The id of the folder to move it into, from get_wiki_tree. Omit to move it to the top level of the wiki.",
    )
    destinationFolderId: Int?,
    @McpToolParam(
      required = false,
      description = "The place to give it among the destination's items, counted from 0 in the order get_wiki_tree " +
        "lists them and not counting the folder itself: 0 puts it first. Omit to put it after the last item.",
    )
    position: Int?,
  ): WikiFolderSummaryToolResult {
    val folder = withAppExceptionsAsToolErrors {
      wikiService.moveFolderToPosition(folderId, destinationFolderId, position)
    }

    return toFolderSummary(folder)
  }

  @McpTool(
    name = "delete_page",
    description = "Delete a page and its content. This cannot be undone.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = true, openWorldHint = false),
  )
  fun deletePage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: Int,
  ): WikiPageSummaryToolResult {
    val page = wikiService.getWikiPageById(pageId)
      ?: throw McpToolException("Page $pageId not found")

    withAppExceptionsAsToolErrors { wikiService.deletePage(pageId) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "delete_folder",
    description = "Delete an empty folder. A folder that still has pages or folders in it is refused: " +
      "move or delete them first. This cannot be undone.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = true, openWorldHint = false),
  )
  fun deleteFolder(
    @McpToolParam(description = "The folder's id, from get_wiki_tree.") folderId: Int,
  ): WikiFolderSummaryToolResult {
    val folder = wikiService.getFolderById(folderId)
      ?: throw McpToolException("Folder $folderId not found")

    withAppExceptionsAsToolErrors { wikiService.deleteFolder(folderId) }

    return toFolderSummary(folder)
  }

  private fun requireWikiExists(wikiId: Int) {
    wikiService.getWikiById(wikiId)
      ?: throw McpToolException("Wiki $wikiId not found")
  }

  private fun requirePageExists(pageId: Int) {
    wikiService.getWikiPageById(pageId)
      ?: throw McpToolException("Page $pageId not found")
  }

  private fun toFolderSummary(folder: WikiFolder): WikiFolderSummaryToolResult {
    return WikiFolderSummaryToolResult(
      id = folder.id,
      name = folder.name,
      wikiId = folder.wikiId,
      parentFolderId = folder.parentFolderId,
    )
  }

  private fun toPageSummary(page: WikiPage): WikiPageSummaryToolResult {
    return WikiPageSummaryToolResult(
      id = page.id,
      name = page.name,
      wikiId = page.wikiId,
      parentFolderId = page.parentFolderId,
      updatedAt = page.updatedAt.toString(),
    )
  }
}
