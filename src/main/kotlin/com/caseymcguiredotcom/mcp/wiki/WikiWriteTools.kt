package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.ent.Wiki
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

    return WikiSummaryToolResult(id = encodeWikiId(wiki.id), name = wiki.name)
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
      id = encodeFolderId(folder.id),
      name = folder.name,
      wikiId = encodeWikiId(folder.wikiId),
      parentFolderId = folder.parentFolderId?.let { encodeFolderId(it) },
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

  private fun fetchWiki(wikiId: String): Wiki {
    return wikiService.getWikiById(decodeWikiId(wikiId))
      ?: throw McpToolException("Wiki $wikiId not found")
  }

  private fun fetchFolder(folderId: String): WikiFolder {
    return wikiService.getFolderById(decodeFolderId(folderId))
      ?: throw McpToolException("Folder $folderId not found")
  }

  private fun fetchPage(pageId: String): WikiPage {
    return wikiService.getWikiPageById(decodePageId(pageId))
      ?: throw McpToolException("Page $pageId not found")
  }

  private fun toPageSummary(page: WikiPage): WikiPageSummaryToolResult {
    return WikiPageSummaryToolResult(
      id = encodePageId(page.id),
      name = page.name,
      wikiId = encodeWikiId(page.wikiId),
      parentFolderId = encodeFolderId(page.parentFolderId),
      updatedAt = page.updatedAt.toString(),
    )
  }
}
