package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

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
}
