package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.db.models.wiki.WikiNodeType
import com.caseymcguiredotcom.db.models.wiki.WikiPlacement
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.graphql.query.WikiGlobalId
import com.caseymcguiredotcom.mcp.McpToolException
import com.caseymcguiredotcom.mcp.wiki.results.WikiFolderSummaryToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiItemSummaryToolResult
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
  private val globalIdCodec: GlobalIdCodec,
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

    return WikiSummaryToolResult(id = globalIdCodec.encode(GqlWiki::class, wiki.id), name = wiki.name)
  }

  @McpTool(
    name = "create_folder",
    description = "Create a folder in a wiki. It is added after the last item of its parent folder.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false),
  )
  fun createFolder(
    @McpToolParam(description = "The wiki's id, from list_wikis.") wikiId: String,
    @McpToolParam(description = "The folder's name.") name: String,
    @McpToolParam(
      required = false,
      description = "The id of the folder to create it in, from get_wiki_tree. Omit to create it at the top level of the wiki.",
    )
    parentFolderId: String?,
  ): WikiFolderSummaryToolResult {
    val wiki = fetchWiki(wikiId)
    val parentFolder = parentFolderId?.let { fetchFolder(it) }

    val folder = withAppExceptionsAsToolErrors { wikiService.createWikiFolder(wiki.id, name, parentFolder?.id) }

    return WikiFolderSummaryToolResult(
      id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      name = folder.name,
      wikiId = globalIdCodec.encode(GqlWiki::class, folder.wikiId),
      parentFolderId = folder.parentFolderId?.let { globalIdCodec.encode(GqlWikiFolder::class, it) },
    )
  }

  @McpTool(
    name = "create_page",
    description = "Create a page in a wiki. It is added after the last item of its parent folder.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false),
  )
  fun createPage(
    @McpToolParam(description = "The wiki's id, from list_wikis.") wikiId: String,
    @McpToolParam(description = "The page's name.") name: String,
    @McpToolParam(required = false, description = "The page's content, as markdown. Omit to create an empty page.")
    content: String?,
    @McpToolParam(
      required = false,
      description = "The id of the folder to create it in, from get_wiki_tree. Omit to create it at the top level of the wiki.",
    )
    parentFolderId: String?,
  ): WikiPageSummaryToolResult {
    val wiki = fetchWiki(wikiId)
    val parentFolder = parentFolderId?.let { fetchFolder(it) }

    val page = withAppExceptionsAsToolErrors {
      wikiService.createWikiPage(wiki.id, name, parentFolder?.id, content ?: "")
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
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: String,
    @McpToolParam(required = false, description = "The page's new name. Omit to keep the name.") name: String?,
    @McpToolParam(required = false, description = "The page's new content, as markdown. Omit to keep the content.")
    content: String?,
  ): WikiPageSummaryToolResult {
    if (name == null && content == null) {
      throw McpToolException("Give a name, content, or both")
    }
    val existingPage = fetchPage(pageId)

    val page = withAppExceptionsAsToolErrors { wikiService.updateWikiPage(existingPage.id, name, content) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "replace_text_in_page",
    description = "Replace one passage of a page's content. oldText must match the content exactly, " +
      "including whitespace, and must occur exactly once; include enough surrounding text to make it unique.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false, openWorldHint = false),
  )
  fun replaceTextInPage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: String,
    @McpToolParam(description = "The exact text to replace.") oldText: String,
    @McpToolParam(description = "The text to put in its place. Empty deletes oldText.") newText: String,
  ): WikiPageSummaryToolResult {
    val existingPage = fetchPage(pageId)

    val page = withAppExceptionsAsToolErrors { wikiService.replaceTextInWikiPage(existingPage.id, oldText, newText) }

    return toPageSummary(page)
  }

  @McpTool(
    name = "move_item",
    description = "Move a page or a folder to a folder and to a place among that folder's items. " +
      "A folder moves with everything in it. To reorder an item inside its folder, " +
      "give that folder as destinationFolderId, or omit it when the item is at the top level.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun moveItem(
    @McpToolParam(description = "The page's or folder's id, from get_wiki_tree.") itemId: String,
    @McpToolParam(
      required = false,
      description = "The id of the folder to move it to, from get_wiki_tree. Omit to move it to the top level of the wiki.",
    )
    destinationFolderId: String?,
    @McpToolParam(
      required = false,
      description = "The id of the page or folder it should come directly after, from get_wiki_tree. " +
        "That item must be in the destination folder. Omit to put it first.",
    )
    afterItemId: String?,
  ): WikiItemSummaryToolResult {
    val placement = toPlacement(afterItemId)

    return when (decodeItemId(itemId).type) {
      WikiNodeType.PAGE -> movePage(fetchPage(itemId), destinationFolderId, placement)
      WikiNodeType.FOLDER -> moveFolder(fetchFolder(itemId), destinationFolderId, placement)
    }
  }

  @McpTool(
    name = "delete_item",
    description = "Delete a page with its content, or an empty folder. A folder that still has pages or folders in it " +
      "is refused: move or delete them first. This cannot be undone.",
    annotations = McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = true, openWorldHint = false),
  )
  fun deleteItem(
    @McpToolParam(description = "The page's or folder's id, from get_wiki_tree.") itemId: String,
  ): WikiItemSummaryToolResult {
    return when (decodeItemId(itemId).type) {
      WikiNodeType.PAGE -> deletePage(fetchPage(itemId))
      WikiNodeType.FOLDER -> deleteFolder(fetchFolder(itemId))
    }
  }

  private fun movePage(
    page: WikiPage,
    destinationFolderId: String?,
    placement: WikiPlacement,
  ): WikiItemSummaryToolResult {
    val destinationFolder = fetchDestinationFolder(page.wikiId, destinationFolderId)

    val movedPage = withAppExceptionsAsToolErrors {
      wikiService.movePage(page.wikiId, page.id, destinationFolder.id, placement)
    }

    return toItemSummary(movedPage)
  }

  private fun moveFolder(
    folder: WikiFolder,
    destinationFolderId: String?,
    placement: WikiPlacement,
  ): WikiItemSummaryToolResult {
    val destinationFolder = fetchDestinationFolder(folder.wikiId, destinationFolderId)

    val movedFolder = withAppExceptionsAsToolErrors {
      wikiService.moveFolder(folder.wikiId, folder.id, destinationFolder.id, placement)
    }

    return toItemSummary(movedFolder)
  }

  private fun deletePage(page: WikiPage): WikiItemSummaryToolResult {
    withAppExceptionsAsToolErrors { wikiService.deletePage(page.id) }

    return toItemSummary(page)
  }

  private fun deleteFolder(folder: WikiFolder): WikiItemSummaryToolResult {
    withAppExceptionsAsToolErrors { wikiService.deleteFolder(folder.id) }

    return toItemSummary(folder)
  }

  private fun toPlacement(afterItemId: String?): WikiPlacement {
    if (afterItemId == null) {
      return WikiPlacement.First
    }

    return WikiPlacement.After(decodeItemId(afterItemId))
  }

  // The top level of a wiki is its root folder, which get_wiki_tree does not list.
  private fun fetchDestinationFolder(wikiId: Int, destinationFolderId: String?): WikiFolder {
    if (destinationFolderId == null) {
      return wikiService.getRootFolderByWikiId(wikiId)
        ?: error("No root folder found for wiki $wikiId")
    }

    val destinationFolder = fetchFolder(destinationFolderId)

    if (destinationFolder.wikiId != wikiId) {
      throw McpToolException("Folder $destinationFolderId belongs to another wiki")
    }

    return destinationFolder
  }

  private fun decodeItemId(itemId: String): WikiGlobalId {
    return globalIdCodec.parseOrNull(itemId)?.let { WikiGlobalId.fromGlobalIdOrNull(it) }
      ?: throw McpToolException("$itemId is not a page or folder id")
  }

  private fun fetchWiki(wikiId: String): Wiki {
    val decodedWikiId = globalIdCodec.decodeOrNull(wikiId, GqlWiki::class)
      ?: throw McpToolException("$wikiId is not a wiki id")

    return wikiService.getWikiById(decodedWikiId)
      ?: throw McpToolException("Wiki $wikiId not found")
  }

  private fun fetchFolder(folderId: String): WikiFolder {
    val decodedFolderId = globalIdCodec.decodeOrNull(folderId, GqlWikiFolder::class)
      ?: throw McpToolException("$folderId is not a folder id")

    return wikiService.getFolderById(decodedFolderId)
      ?: throw McpToolException("Folder $folderId not found")
  }

  private fun fetchPage(pageId: String): WikiPage {
    val decodedPageId = globalIdCodec.decodeOrNull(pageId, GqlWikiPage::class)
      ?: throw McpToolException("$pageId is not a page id")

    return wikiService.getWikiPageById(decodedPageId)
      ?: throw McpToolException("Page $pageId not found")
  }

  private fun toItemSummary(page: WikiPage): WikiItemSummaryToolResult {
    return WikiItemSummaryToolResult(
      id = globalIdCodec.encode(GqlWikiPage::class, page.id),
      type = "page",
      name = page.name,
      wikiId = globalIdCodec.encode(GqlWiki::class, page.wikiId),
      parentFolderId = globalIdCodec.encode(GqlWikiFolder::class, page.parentFolderId),
    )
  }

  private fun toItemSummary(folder: WikiFolder): WikiItemSummaryToolResult {
    return WikiItemSummaryToolResult(
      id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      type = "folder",
      name = folder.name,
      wikiId = globalIdCodec.encode(GqlWiki::class, folder.wikiId),
      parentFolderId = folder.parentFolderId?.let { globalIdCodec.encode(GqlWikiFolder::class, it) },
    )
  }

  private fun toPageSummary(page: WikiPage): WikiPageSummaryToolResult {
    return WikiPageSummaryToolResult(
      id = globalIdCodec.encode(GqlWikiPage::class, page.id),
      name = page.name,
      wikiId = globalIdCodec.encode(GqlWiki::class, page.wikiId),
      parentFolderId = globalIdCodec.encode(GqlWikiFolder::class, page.parentFolderId),
      updatedAt = page.updatedAt.toString(),
    )
  }
}
