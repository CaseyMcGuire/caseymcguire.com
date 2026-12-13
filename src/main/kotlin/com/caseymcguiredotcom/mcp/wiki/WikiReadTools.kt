package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.db.models.wiki.WikiTreeFolder
import com.caseymcguiredotcom.db.models.wiki.WikiTreeNode
import com.caseymcguiredotcom.db.models.wiki.WikiTreePage
import com.caseymcguiredotcom.mcp.McpToolException
import com.caseymcguiredotcom.mcp.wiki.results.WikiListToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiPageDetailsToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiSummaryToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiTreeNodeToolResult
import com.caseymcguiredotcom.mcp.wiki.results.WikiTreeToolResult
import com.caseymcguiredotcom.services.WikiService
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

@Component
class WikiReadTools(
  private val wikiService: WikiService,
) {
  companion object {
    private const val WIKIS_PER_PAGE = 100
  }

  @McpTool(
    name = "list_wikis",
    description = "List the wikis on the site, newest first, with each wiki's id and name. " +
      "Returns up to 100 at a time. When nextAfterId is not null there are more: " +
      "call again with afterId set to it.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun listWikis(
    @McpToolParam(required = false, description = "The nextAfterId of the previous call. Omit for the first call.")
    afterId: String?,
  ): WikiListToolResult {
    val wikis = wikiService.getWikis(afterId = afterId?.let { decodeWikiId(it) }, num = WIKIS_PER_PAGE + 1)
    val page = wikis.take(WIKIS_PER_PAGE)
    val hasMore = wikis.size > WIKIS_PER_PAGE

    return WikiListToolResult(
      wikis = page.map { WikiSummaryToolResult(id = encodeWikiId(it.id), name = it.name) },
      nextAfterId = if (hasMore) encodeWikiId(page.last().id) else null,
    )
  }

  @McpTool(
    name = "get_wiki_tree",
    description = "Show a wiki's folders and pages as a nested tree, in display order. " +
      "Page content is not included; read a page with get_page.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun getWikiTree(
    @McpToolParam(description = "The wiki's id, from list_wikis.") wikiId: String,
  ): WikiTreeToolResult {
    val wiki = wikiService.getWikiById(decodeWikiId(wikiId))
      ?: throw McpToolException("Wiki $wikiId not found")

    return WikiTreeToolResult(
      wikiId = encodeWikiId(wiki.id),
      name = wiki.name,
      children = wikiService.getWikiTree(wiki.id).map { toTreeNodeResult(it) },
    )
  }

  @McpTool(
    name = "get_page",
    description = "Read a wiki page: its name and its content, which is markdown.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun getPage(
    @McpToolParam(description = "The page's id, from get_wiki_tree.") pageId: String,
  ): WikiPageDetailsToolResult {
    val page = wikiService.getWikiPageById(decodePageId(pageId))
      ?: throw McpToolException("Page $pageId not found")

    return WikiPageDetailsToolResult(
      id = encodePageId(page.id),
      name = page.name,
      content = page.content,
      wikiId = encodeWikiId(page.wikiId),
      parentFolderId = encodeFolderId(page.parentFolderId),
      updatedAt = page.updatedAt.toString(),
    )
  }

  private fun toTreeNodeResult(node: WikiTreeNode): WikiTreeNodeToolResult {
    return when (node) {
      is WikiTreeFolder -> WikiTreeNodeToolResult(
        id = encodeFolderId(node.folder.id),
        type = "folder",
        name = node.folder.name,
        children = node.children.map { toTreeNodeResult(it) },
      )

      is WikiTreePage -> WikiTreeNodeToolResult(
        id = encodePageId(node.page.id),
        type = "page",
        name = node.page.name,
        children = null,
      )
    }
  }
}
