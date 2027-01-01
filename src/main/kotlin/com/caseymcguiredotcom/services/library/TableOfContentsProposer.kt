package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.policies.TableOfContentsIsValid
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.aichat.AiChatClients
import org.slf4j.LoggerFactory
import org.springframework.ai.anthropic.AnthropicChatOptions
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.converter.BeanOutputConverter
import org.springframework.stereotype.Service
import tools.jackson.databind.json.JsonMapper

/**
 * Asks AI to propose a table of contents for a document that has none, from the opening words of
 * each of its pages. The proposal is returned for a person to review and is not saved.
 *
 * The model is given a schema its reply must match. Such a schema cannot nest inside itself, so
 * the model replies with a flat list in which each entry has a level, and the entries are nested
 * here.
 */
@Service
class TableOfContentsProposer(
  private val aiChatClients: AiChatClients,
  private val documentService: DocumentService,
  private val sessionService: SessionService,
  private val tableOfContentsIsValid: TableOfContentsIsValid,
  jsonMapper: JsonMapper,
) {
  companion object {
    private val MODEL = AiChatModel.CLAUDE_SONNET_5_6
    private const val WORDS_READ_FROM_EACH_PAGE = 40
    private val WHITESPACE = Regex("\\s+")

    private val INSTRUCTIONS = """
      You are given the opening words of every page of a document. Each line starts with the page's number.

      Work out the document's table of contents from the headings that appear at the top of pages: parts, chapters and, where they are clearly marked, sections. Leave out running headers, page numbers and anything else that is not a heading.

      List the entries in reading order. For each entry give:
      - title: the heading, in its own wording
      - pageNumber: the number of the page the entry starts on, taken from the pages given
      - level: 0 for an entry at the top level, 1 for an entry nested under the nearest level 0 entry before it, 2 for an entry nested under the nearest level 1 entry before it, and so on. A chapter inside a part is one level deeper than the part, and a section inside a chapter is one level deeper than the chapter.

      If the pages show no headings, give no entries.
    """.trimIndent()
  }

  private val log = LoggerFactory.getLogger(TableOfContentsProposer::class.java)

  private val replyConverter = BeanOutputConverter(ProposedTableOfContents::class.java, jsonMapper)

  fun proposeTableOfContents(assetId: Long): TableOfContentsProposal {
    sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
    val document = documentService.findDocument(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    if (document.status != AssetStatus.INGESTED) {
      return TableOfContentsProposal.NotIngested
    }

    val firstChunkOfEachPage = fetchFirstChunkOfEachPage(assetId)
    if (firstChunkOfEachPage.isEmpty()) {
      return TableOfContentsProposal.NoReadableText
    }

    val chatClient = aiChatClients.findClient(MODEL.provider)
      ?: return TableOfContentsProposal.AiNotAvailable

    val reply = try {
      askForTableOfContents(chatClient, firstChunkOfEachPage)
    } catch (e: Exception) {
      log.error("The request for a table of contents of asset {} failed", assetId, e)

      return TableOfContentsProposal.AiRequestFailed
    }

    val proposedEntries = readEntries(reply)
      ?: return TableOfContentsProposal.InvalidProposal

    if (proposedEntries.isEmpty()) {
      return TableOfContentsProposal.NoHeadingsFound
    }

    if (!haveLevelsThatNest(proposedEntries)) {
      log.warn("The table of contents proposed for asset {} was refused: its levels do not nest", assetId)

      return TableOfContentsProposal.InvalidProposal
    }

    val tableOfContents = nestEntries(proposedEntries, level = 0)

    val problem = findProblem(tableOfContents, lastPage = firstChunkOfEachPage.last().pageNumber)
    if (problem != null) {
      log.warn("The table of contents proposed for asset {} was refused: {}", assetId, problem)

      return TableOfContentsProposal.InvalidProposal
    }

    return TableOfContentsProposal.Proposed(tableOfContents)
  }

  private fun fetchFirstChunkOfEachPage(assetId: Long): List<AssetChunk> {
    return documentService
      .fetchAllChunks(assetId)
      .distinctBy { it.pageNumber }
  }

  private fun askForTableOfContents(chatClient: ChatClient, firstChunkOfEachPage: List<AssetChunk>): String {
    val openingOfEachPage = firstChunkOfEachPage.joinToString("\n") { chunk ->
      val openingWords = chunk.content
        .split(WHITESPACE)
        .take(WORDS_READ_FROM_EACH_PAGE)
        .joinToString(" ")

      "Page ${chunk.pageNumber}: $openingWords"
    }

    val options = AnthropicChatOptions.builder()
      .model(MODEL.providerModelId)
      .outputSchema(replyConverter.jsonSchema)

    return chatClient.prompt()
      .options(options)
      .system(INSTRUCTIONS)
      .user(openingOfEachPage)
      .call()
      .content() ?: error("AI returned no content")
  }

  private fun readEntries(reply: String): List<ProposedEntry>? {
    return try {
      replyConverter.convert(reply)?.entries
    } catch (e: Exception) {
      log.warn("A proposed table of contents could not be read from the model's reply", e)

      null
    }
  }

  private fun haveLevelsThatNest(entries: List<ProposedEntry>): Boolean {
    val startsAtTopLevel = entries.first().level == 0
    val neverSkipsALevel = entries.zipWithNext().all { it.second.level in 0..it.first.level + 1 }

    return startsAtTopLevel && neverSkipsALevel
  }

  /** Nests a list whose levels nest: each entry of the given level takes the deeper entries that follow it as its children. */
  private fun nestEntries(entries: List<ProposedEntry>, level: Int): List<TableOfContentsEntry> {
    val indexOfEachEntryOfLevel = entries.indices.filter { entries[it].level == level }

    return indexOfEachEntryOfLevel.mapIndexed { number, index ->
      val indexOfNextEntryOfLevel = indexOfEachEntryOfLevel.getOrElse(number + 1) { entries.size }

      TableOfContentsEntry(
        title = entries[index].title.trim(),
        pageNumber = entries[index].pageNumber,
        children = nestEntries(entries.subList(index + 1, indexOfNextEntryOfLevel), level + 1),
      )
    }
  }

  private fun findProblem(tableOfContents: List<TableOfContentsEntry>, lastPage: Int): String? {
    val problemWithAnEntry = tableOfContentsIsValid.findProblem(tableOfContents)
    if (problemWithAnEntry != null) {
      return problemWithAnEntry.message
    }

    val pageNumbers = listInReadingOrder(tableOfContents).mapNotNull { it.pageNumber }

    val pageAfterTheLast = pageNumbers.firstOrNull { it > lastPage }
    if (pageAfterTheLast != null) {
      return "an entry is on page $pageAfterTheLast, and the last page with text is $lastPage"
    }

    val goesBackwards = pageNumbers.zipWithNext().any { it.second < it.first }
    if (goesBackwards) {
      return "the entries' pages go backwards"
    }

    return null
  }

  private fun listInReadingOrder(entries: List<TableOfContentsEntry>): List<TableOfContentsEntry> {
    return entries.flatMap { listOf(it) + listInReadingOrder(it.children) }
  }
}

/** The reply the model is asked for. */
private data class ProposedTableOfContents(
  val entries: List<ProposedEntry>,
)

private data class ProposedEntry(
  val title: String,
  val pageNumber: Int,
  val level: Int,
)
