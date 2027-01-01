package com.caseymcguiredotcom.mcp.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.mcp.McpToolException
import com.caseymcguiredotcom.mcp.library.results.LibraryAssetListToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryAssetTableOfContentsToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryAssetPassagesToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryAssetSummaryToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryTableOfContentsEntryToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryPassageToolResult
import com.caseymcguiredotcom.mcp.library.results.LibrarySearchMatchToolResult
import com.caseymcguiredotcom.mcp.library.results.LibrarySearchToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryTextMatchToolResult
import com.caseymcguiredotcom.mcp.library.results.LibraryTextMatchesToolResult
import com.caseymcguiredotcom.mcp.withAppExceptionsAsToolErrors
import com.caseymcguiredotcom.services.library.AssetSearchService
import com.caseymcguiredotcom.services.library.DocumentService
import com.caseymcguiredotcom.services.library.getLoadedMetadata
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

@Component
class LibraryTools(
  private val documentService: DocumentService,
  private val assetSearchService: AssetSearchService,
  private val globalIdCodec: GlobalIdCodec,
) {
  companion object {
    private const val DEFAULT_SEARCH_MATCHES = 8
    private const val MAX_SEARCH_MATCHES = 20
    private const val MAX_ASSETS_PER_SEARCH = 20
    private const val ASSETS_PER_PAGE = 100
    private const val DEFAULT_PASSAGES_PER_READ = 10
    private const val MAX_PASSAGES_PER_READ = 50
    private const val MAX_TEXT_MATCHES = 25
    private const val CHARACTERS_AROUND_A_MATCH = 80
  }

  @McpTool(
    name = "search_library",
    description = "Search the text of the PDF documents uploaded to the library. The search is by meaning, " +
      "so ask a question or describe what you are looking for; exact keywords are not required. " +
      "Returns the best-matching passages, best first, each with the document it is from, its page number " +
      "and a similarity score where 1 is an exact match. Searches every document unless assetIds is given, " +
      "which limits the search to those documents. To read more of a document around a passage, " +
      "call read_library_asset with the passage's assetId and position.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun searchLibrary(
    @McpToolParam(description = "What to look for, as a question or a description.") query: String,
    @McpToolParam(required = false, description = "How many passages to return, from 1 to 20. Defaults to 8.")
    limit: Int?,
    @McpToolParam(
      required = false,
      description = "Ids of up to 20 documents to search within, from list_library_assets or an earlier " +
        "search. Omit to search every document.",
    )
    assetIds: List<String>?,
  ): LibrarySearchToolResult {
    val matchLimit = limit ?: DEFAULT_SEARCH_MATCHES
    requireInRange("limit", matchLimit, 1..MAX_SEARCH_MATCHES)

    val assetIdsToSearch = assetIds?.let { decodeAssetIdsToSearch(it) }

    val searchResults = withAppExceptionsAsToolErrors {
      assetSearchService.search(query, matchLimit, assetIdsToSearch)
    }

    return LibrarySearchToolResult(
      matches = searchResults.map {
        LibrarySearchMatchToolResult(
          assetId = encodeAssetId(it.asset),
          assetName = it.asset.getLoadedMetadata().displayName,
          pageNumber = it.chunk.pageNumber,
          position = it.chunk.position,
          text = it.chunk.content,
          similarity = it.similarity,
        )
      },
    )
  }

  @McpTool(
    name = "list_library_assets",
    description = "List the documents uploaded to the library, newest first, with each one's id, file name and " +
      "status. Only documents whose status is INGESTED can be searched or read. Returns up to 100 at a time. " +
      "When nextAfterId is not null there are more: call again with afterId set to it.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun listLibraryAssets(
    @McpToolParam(required = false, description = "The nextAfterId of the previous call. Omit for the first call.")
    afterId: String?,
  ): LibraryAssetListToolResult {
    val assets = documentService.fetchDocumentsOfAllUsers(
      afterAssetId = afterId?.let { decodeAssetId(it) },
      limit = ASSETS_PER_PAGE + 1,
    )
    val page = assets.take(ASSETS_PER_PAGE)
    val hasMore = assets.size > ASSETS_PER_PAGE

    return LibraryAssetListToolResult(
      assets = page.map {
        LibraryAssetSummaryToolResult(
          id = encodeAssetId(it),
          name = it.getLoadedMetadata().displayName,
          status = it.status.name,
          uploadedAt = it.createdAt.toString(),
        )
      },
      nextAfterId = if (hasMore) encodeAssetId(page.last()) else null,
    )
  }

  @McpTool(
    name = "read_library_asset",
    description = "Read a library document's text as a run of consecutive passages, in reading order. " +
      "Each passage repeats the last few words of the one before it. Start at position 0 to read from the " +
      "beginning, at a position from search_library to read on from a match, or at a page with fromPage. " +
      "To read or summarize one chapter or section, call get_library_asset_table_of_contents, then read " +
      "with fromPage set to that entry's page and toPage set to the page the next entry starts on; each " +
      "passage says which page it is on. When the document has no table of contents, find the headings with " +
      "find_text_in_library_asset. " +
      "When nextFromPosition is not null there is more: call again with fromPosition set to it, " +
      "and with the same toPage if you gave one.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun readLibraryAsset(
    @McpToolParam(description = "The document's id, from search_library or list_library_assets.") assetId: String,
    @McpToolParam(
      required = false,
      description = "The position of the first passage to return. Defaults to 0. Not allowed with fromPage.",
    )
    fromPosition: Int?,
    @McpToolParam(
      required = false,
      description = "Start at the first passage on this page, counting from 1, or on the next page that " +
        "has text. Not allowed with fromPosition.",
    )
    fromPage: Int?,
    @McpToolParam(
      required = false,
      description = "Return no passage after this page, counting from 1. Omit to read to the end of the document.",
    )
    toPage: Int?,
    @McpToolParam(required = false, description = "How many passages to return, from 1 to 50. Defaults to 10.")
    count: Int?,
  ): LibraryAssetPassagesToolResult {
    if (fromPosition != null && fromPage != null) {
      throw McpToolException("Give fromPosition or fromPage, not both")
    }

    val passageCount = count ?: DEFAULT_PASSAGES_PER_READ
    requireInRange("count", passageCount, 1..MAX_PASSAGES_PER_READ)

    if (toPage != null) {
      requireInRange("toPage", toPage, (fromPage ?: 1)..Int.MAX_VALUE)
    }

    val asset = documentService.findDocument(decodeAssetId(assetId))
      ?: throw McpToolException("Asset $assetId not found")

    val chunks = if (fromPage != null) {
      requireInRange("fromPage", fromPage, 1..Int.MAX_VALUE)

      documentService.fetchChunksFromPage(
        assetId = asset.id,
        fromPage = fromPage,
        toPage = toPage,
        limit = passageCount + 1,
      )
    } else {
      val firstPosition = fromPosition ?: 0
      requireInRange("fromPosition", firstPosition, 0..Int.MAX_VALUE)

      documentService.fetchChunksFromPosition(
        assetId = asset.id,
        fromPosition = firstPosition,
        toPage = toPage,
        limit = passageCount + 1,
      )
    }

    val page = chunks.take(passageCount)
    val hasMore = chunks.size > passageCount

    return LibraryAssetPassagesToolResult(
      assetId = encodeAssetId(asset),
      assetName = asset.getLoadedMetadata().displayName,
      passages = page.map {
        LibraryPassageToolResult(position = it.position, pageNumber = it.pageNumber, text = it.content)
      },
      nextFromPosition = if (hasMore) page.last().position + 1 else null,
    )
  }

  @McpTool(
    name = "find_text_in_library_asset",
    description = "Find the passages of one library document that contain an exact piece of text, ignoring " +
      "capitals. To find a chapter or section, call get_library_asset_table_of_contents first; use this " +
      "when that returns no entries. Then look for the chapter's heading to find where it starts and for " +
      "the next heading to find where it ends, and call read_library_asset from the first position. " +
      "Look for the words the document prints: many books head a chapter with its title alone, so when " +
      "you only have a chapter's number, first read the book's opening pages with read_library_asset from " +
      "position 0 to learn its title and the next chapter's. " +
      "A heading usually also appears on the book's contents page, so expect more than one match. Returns up to " +
      "25 matches in reading order, each with its position, page number and the text around the match; " +
      "totalMatches says how many there are in all.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun findTextInLibraryAsset(
    @McpToolParam(description = "The document's id, from search_library or list_library_assets.") assetId: String,
    @McpToolParam(description = "The exact text to find, such as a chapter heading.") text: String,
  ): LibraryTextMatchesToolResult {
    val textToFind = text.trim().replace(Regex("\\s+"), " ")
    if (textToFind.isEmpty()) {
      throw McpToolException("text must not be blank")
    }

    val asset = documentService.findDocument(decodeAssetId(assetId))
      ?: throw McpToolException("Asset $assetId not found")

    val matchingChunks = documentService.fetchChunksContaining(asset.id, textToFind)

    return LibraryTextMatchesToolResult(
      assetId = encodeAssetId(asset),
      assetName = asset.getLoadedMetadata().displayName,
      matches = matchingChunks.take(MAX_TEXT_MATCHES).map {
        LibraryTextMatchToolResult(
          position = it.position,
          pageNumber = it.pageNumber,
          excerpt = buildExcerptAround(it.content, textToFind),
        )
      },
      totalMatches = matchingChunks.size,
    )
  }

  @McpTool(
    name = "get_library_asset_table_of_contents",
    description = "Get the table of contents of one library document: its parts, chapters and sections, nested " +
      "as the document nests them, each with its title and the page it starts on. Call this first when " +
      "asked about a chapter or section, for example to summarize one. To read an entry, call " +
      "read_library_asset with fromPage set to its pageNumber, and stop at the page the next entry starts " +
      "on. An entry runs until the next entry at its own level or above, so it includes its children. " +
      "pageNumber is missing for an entry that points at no page. entries is empty when the document has " +
      "no table of contents; then look for headings with find_text_in_library_asset.",
    annotations = McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false),
  )
  fun getLibraryAssetTableOfContents(
    @McpToolParam(description = "The document's id, from search_library or list_library_assets.") assetId: String,
  ): LibraryAssetTableOfContentsToolResult {
    val asset = documentService.findDocument(decodeAssetId(assetId))
      ?: throw McpToolException("Asset $assetId not found")

    return LibraryAssetTableOfContentsToolResult(
      assetId = encodeAssetId(asset),
      assetName = asset.getLoadedMetadata().displayName,
      entries = asset.getLoadedMetadata().tableOfContents.orEmpty().map { toTableOfContentsEntryResult(it) },
    )
  }

  private fun toTableOfContentsEntryResult(entry: TableOfContentsEntry): LibraryTableOfContentsEntryToolResult {
    return LibraryTableOfContentsEntryToolResult(
      title = entry.title,
      pageNumber = entry.pageNumber,
      children = entry.children.map { toTableOfContentsEntryResult(it) },
    )
  }

  /**
   * Returns the first place the text appears in a passage, with up to 80 characters either side of it,
   * so the caller can tell a real heading from a mention without being sent the whole passage.
   */
  private fun buildExcerptAround(content: String, text: String): String {
    val matchStart = content.indexOf(text, ignoreCase = true)
    val excerptStart = (matchStart - CHARACTERS_AROUND_A_MATCH).coerceAtLeast(0)
    val excerptEnd = (matchStart + text.length + CHARACTERS_AROUND_A_MATCH).coerceAtMost(content.length)

    return content.substring(excerptStart, excerptEnd)
  }

  private fun decodeAssetIdsToSearch(assetIds: List<String>): List<Long> {
    requireInRange("the number of assetIds", assetIds.size, 1..MAX_ASSETS_PER_SEARCH)

    return assetIds.map { assetId ->
      val asset = documentService.findDocument(decodeAssetId(assetId))
        ?: throw McpToolException("Asset $assetId not found")

      asset.id
    }
  }

  private fun requireInRange(parameterName: String, value: Int, range: IntRange) {
    if (value !in range) {
      throw McpToolException("$parameterName must be between ${range.first} and ${range.last}, but was $value")
    }
  }

  private fun encodeAssetId(asset: Asset): String {
    return globalIdCodec.encode(GqlAsset::class, asset.id)
  }

  private fun decodeAssetId(assetId: String): Long {
    return globalIdCodec.decodeLongOrNull(assetId, GqlAsset::class)
      ?: throw McpToolException("$assetId is not an asset id")
  }
}
