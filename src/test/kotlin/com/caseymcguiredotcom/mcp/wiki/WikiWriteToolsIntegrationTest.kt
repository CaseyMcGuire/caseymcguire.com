package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.ent.WikiFolder
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.JsonNode

class WikiWriteToolsIntegrationTest @Autowired constructor(
  private val mcp: TestMcpClient,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

  @Test
  fun `create_wiki creates a wiki that pages can be added to`() {
    val name = testWikis.generateWikiName()

    val wiki = mcp.callTool("create_wiki", mapOf("name" to name))
    val page = mcp.callTool("create_page", mapOf("wikiId" to wiki.path("id").asInt(), "name" to "First page"))

    assertThat(wiki.path("name").asString()).isEqualTo(name)
    assertThat(testWikis.fetchWikisNamed(name).map { it.id }).containsExactly(wiki.path("id").asInt())
    assertThat(testWikis.findPage(page.path("id").asInt())?.wikiId).isEqualTo(wiki.path("id").asInt())
  }

  @Test
  fun `create_wiki reports a name that is already taken`() {
    val existingWiki = testWikis.createWiki()

    val error = mcp.callToolExpectingError("create_wiki", mapOf("name" to existingWiki.name))

    assertThat(error).isNotBlank()
    assertThat(testWikis.fetchWikisNamed(existingWiki.name)).hasSize(1)
  }

  @Test
  fun `create_folder creates a folder at the top level or inside another folder`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)

    val topLevelFolder = mcp.callTool("create_folder", mapOf("wikiId" to wiki.id, "name" to "Top"))
    val nestedFolder = mcp.callTool(
      "create_folder",
      mapOf("wikiId" to wiki.id, "name" to "Nested", "parentFolderId" to topLevelFolder.path("id").asInt()),
    )

    assertThat(topLevelFolder.path("parentFolderId").asInt()).isEqualTo(root.id)
    assertThat(testWikis.findFolder(topLevelFolder.path("id").asInt())?.name).isEqualTo("Top")
    assertThat(testWikis.findFolder(nestedFolder.path("id").asInt())?.parentFolderId)
      .isEqualTo(topLevelFolder.path("id").asInt())
  }

  @Test
  fun `create_folder reports a wiki that does not exist`() {
    val error = mcp.callToolExpectingError("create_folder", mapOf("wikiId" to -1, "name" to "Folder"))

    assertThat(error).contains("Wiki -1 not found")
  }

  @Test
  fun `create_page creates a page with its content in the given folder`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val folder = testWikis.createFolder(root)

    val result = mcp.callTool(
      "create_page",
      mapOf("wikiId" to wiki.id, "name" to "Notes", "content" to "# Heading", "parentFolderId" to folder.id),
    )

    val page = checkNotNull(testWikis.findPage(result.path("id").asInt()))
    assertThat(page.name).isEqualTo("Notes")
    assertThat(page.content).isEqualTo("# Heading")
    assertThat(page.parentFolderId).isEqualTo(folder.id)
    assertThat(result.path("parentFolderId").asInt()).isEqualTo(folder.id)
  }

  @Test
  fun `create_page creates an empty page at the top level when no content or folder is given`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)

    val result = mcp.callTool("create_page", mapOf("wikiId" to wiki.id, "name" to "Notes"))

    val page = checkNotNull(testWikis.findPage(result.path("id").asInt()))
    assertThat(page.content).isEmpty()
    assertThat(page.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `create_page reports a wiki that does not exist`() {
    val error = mcp.callToolExpectingError("create_page", mapOf("wikiId" to -1, "name" to "Notes"))

    assertThat(error).contains("Wiki -1 not found")
  }

  @Test
  fun `create_page reports a folder that belongs to another wiki`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val otherRoot = testWikis.createRootFolder(testWikis.createWiki())

    val error = mcp.callToolExpectingError(
      "create_page",
      mapOf("wikiId" to wiki.id, "name" to "Notes", "parentFolderId" to otherRoot.id),
    )

    assertThat(error).isNotBlank()
    assertThat(testWikis.fetchPagesIn(root)).isEmpty()
    assertThat(testWikis.fetchPagesIn(otherRoot)).isEmpty()
  }

  @Test
  fun `update_page changes only what it is given`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, name = "Notes", content = "content")

    mcp.callTool("update_page", mapOf("pageId" to page.id, "name" to "Renamed"))
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("Renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("content")

    mcp.callTool("update_page", mapOf("pageId" to page.id, "content" to "edited"))
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("Renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("edited")
  }

  @Test
  fun `update_page reports a call that gives neither a name nor content`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)

    val error = mcp.callToolExpectingError("update_page", mapOf("pageId" to page.id))

    assertThat(error).contains("Give a name, content, or both")
  }

  @Test
  fun `update_page reports a page that does not exist`() {
    val error = mcp.callToolExpectingError("update_page", mapOf("pageId" to -1, "content" to "edited"))

    assertThat(error).contains("Page -1 not found")
  }

  @Test
  fun `replace_text_in_page replaces a passage that occurs once`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, content = "one two three")

    mcp.callTool("replace_text_in_page", mapOf("pageId" to page.id, "oldText" to "two", "newText" to "2"))

    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one 2 three")
  }

  @Test
  fun `replace_text_in_page reports text that is missing or occurs more than once`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, content = "one two two")

    val missingError = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to page.id, "oldText" to "four", "newText" to "4"),
    )
    val repeatedError = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to page.id, "oldText" to "two", "newText" to "2"),
    )

    assertThat(missingError).contains("not found in the page")
    assertThat(repeatedError).contains("occurs 2 times")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one two two")
  }

  @Test
  fun `replace_text_in_page reports a page that does not exist`() {
    val error = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to -1, "oldText" to "a", "newText" to "b"),
    )

    assertThat(error).contains("Page -1 not found")
  }

  @Test
  fun `move_page moves a page to a position in another folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, displayOrder = "n", name = "Folder")
    testWikis.createPage(folder, displayOrder = "n", name = "First")
    testWikis.createPage(folder, displayOrder = "p", name = "Second")
    val page = testWikis.createPage(root, displayOrder = "p", name = "Moved")

    val result = mcp.callTool(
      "move_page",
      mapOf("pageId" to page.id, "destinationFolderId" to folder.id, "position" to 1),
    )

    assertThat(result.path("parentFolderId").asInt()).isEqualTo(folder.id)
    assertThat(fetchNamesInTopLevelFolder(folder)).containsExactly("First", "Moved", "Second")
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Folder")
  }

  @Test
  fun `move_page puts a page last at the top level when no folder or position is given`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, displayOrder = "n", name = "Folder")
    testWikis.createPage(root, displayOrder = "p", name = "Existing")
    val page = testWikis.createPage(folder, name = "Moved")

    val result = mcp.callTool("move_page", mapOf("pageId" to page.id))

    assertThat(result.path("parentFolderId").asInt()).isEqualTo(root.id)
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Folder", "Existing", "Moved")
  }

  @Test
  fun `move_page reorders a page inside its folder without counting the page itself`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, displayOrder = "n", name = "Moved")
    testWikis.createPage(root, displayOrder = "p", name = "Second")
    testWikis.createPage(root, displayOrder = "r", name = "Third")

    mcp.callTool("move_page", mapOf("pageId" to page.id, "position" to 2))
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Second", "Third", "Moved")

    mcp.callTool("move_page", mapOf("pageId" to page.id, "position" to 1))
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Second", "Moved", "Third")
  }

  @Test
  fun `move_page makes room when the first item's position leaves none before it`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    testWikis.createPage(root, displayOrder = "a", name = "First")
    testWikis.createFolder(root, displayOrder = "b", name = "Folder")
    val page = testWikis.createPage(root, displayOrder = "c", name = "Moved")

    mcp.callTool("move_page", mapOf("pageId" to page.id, "position" to 0))

    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Moved", "First", "Folder")
  }

  @Test
  fun `move_page reports a position that is out of range`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)
    val page = testWikis.createPage(root, displayOrder = "b")

    val error = mcp.callToolExpectingError(
      "move_page",
      mapOf("pageId" to page.id, "destinationFolderId" to folder.id, "position" to 1),
    )

    assertThat(error).contains("Position 1 is out of range; it must be from 0 to 0")
    assertThat(testWikis.findPage(page.id)?.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `move_page reports a folder that belongs to another wiki`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val otherRoot = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)

    val error = mcp.callToolExpectingError(
      "move_page",
      mapOf("pageId" to page.id, "destinationFolderId" to otherRoot.id),
    )

    assertThat(error).contains("Folder ${otherRoot.id} does not belong to wiki ${root.wikiId}")
    assertThat(testWikis.findPage(page.id)?.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `move_page reports a page that does not exist`() {
    val error = mcp.callToolExpectingError("move_page", mapOf("pageId" to -1))

    assertThat(error).contains("Page -1 not found")
  }

  @Test
  fun `move_folder moves a folder and what is in it into another folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val destination = testWikis.createFolder(root, displayOrder = "n", name = "Destination")
    val folder = testWikis.createFolder(root, displayOrder = "p", name = "Moved")
    val pageInFolder = testWikis.createPage(folder)

    val result = mcp.callTool(
      "move_folder",
      mapOf("folderId" to folder.id, "destinationFolderId" to destination.id),
    )

    assertThat(result.path("parentFolderId").asInt()).isEqualTo(destination.id)
    assertThat(fetchNamesInTopLevelFolder(destination)).containsExactly("Moved")
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Destination")
    assertThat(testWikis.findPage(pageInFolder.id)?.parentFolderId).isEqualTo(folder.id)
  }

  @Test
  fun `move_folder reorders a folder among the pages of the top level`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    testWikis.createPage(root, displayOrder = "n", name = "First")
    testWikis.createPage(root, displayOrder = "p", name = "Second")
    val folder = testWikis.createFolder(root, displayOrder = "r", name = "Moved")

    mcp.callTool("move_folder", mapOf("folderId" to folder.id, "position" to 1))

    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("First", "Moved", "Second")
  }

  @Test
  fun `move_folder reports a folder that is moved into itself`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)

    val error = mcp.callToolExpectingError(
      "move_folder",
      mapOf("folderId" to folder.id, "destinationFolderId" to folder.id),
    )

    assertThat(error).contains("A folder cannot be moved into itself or into a folder inside it")
    assertThat(testWikis.findFolder(folder.id)?.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `move_folder reports a folder that does not exist`() {
    val error = mcp.callToolExpectingError("move_folder", mapOf("folderId" to -1))

    assertThat(error).contains("Folder -1 not found")
  }

  @Test
  fun `delete_page deletes a page and returns its summary`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, name = "Notes")

    val result = mcp.callTool("delete_page", mapOf("pageId" to page.id))

    assertThat(result.path("id").asInt()).isEqualTo(page.id)
    assertThat(result.path("name").asString()).isEqualTo("Notes")
    assertThat(testWikis.findPage(page.id)).isNull()
  }

  @Test
  fun `delete_page reports a page that does not exist`() {
    val error = mcp.callToolExpectingError("delete_page", mapOf("pageId" to -1))

    assertThat(error).contains("Page -1 not found")
  }

  @Test
  fun `delete_folder deletes an empty folder and returns its summary`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, name = "Drafts")

    val result = mcp.callTool("delete_folder", mapOf("folderId" to folder.id))

    assertThat(result.path("id").asInt()).isEqualTo(folder.id)
    assertThat(result.path("name").asString()).isEqualTo("Drafts")
    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `delete_folder reports a folder that still has something in it`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)
    val page = testWikis.createPage(folder)

    val error = mcp.callToolExpectingError("delete_folder", mapOf("folderId" to folder.id))

    assertThat(error).contains("A folder that still has pages or folders in it cannot be deleted")
    assertThat(testWikis.findFolder(folder.id)).isNotNull()
    assertThat(testWikis.findPage(page.id)).isNotNull()
  }

  @Test
  fun `delete_folder reports a wiki's root folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())

    val error = mcp.callToolExpectingError("delete_folder", mapOf("folderId" to root.id))

    assertThat(error).contains("A wiki's root folder cannot be deleted")
    assertThat(testWikis.findFolder(root.id)).isNotNull()
  }

  @Test
  fun `delete_folder reports a folder that does not exist`() {
    val error = mcp.callToolExpectingError("delete_folder", mapOf("folderId" to -1))

    assertThat(error).contains("Folder -1 not found")
  }

  private fun fetchTopLevelNames(wikiId: Int): List<String> {
    return fetchTopLevelNodes(wikiId).map { it.path("name").asString() }
  }

  private fun fetchNamesInTopLevelFolder(folder: WikiFolder): List<String> {
    val folderNode = fetchTopLevelNodes(folder.wikiId)
      .first { it.path("type").asString() == "folder" && it.path("id").asInt() == folder.id }

    return folderNode.path("children").values().map { it.path("name").asString() }
  }

  // The wiki's top-level items, in the order get_wiki_tree lists them.
  private fun fetchTopLevelNodes(wikiId: Int): List<JsonNode> {
    return mcp.callTool("get_wiki_tree", mapOf("wikiId" to wikiId))
      .path("children")
      .values()
      .toList()
  }
}
