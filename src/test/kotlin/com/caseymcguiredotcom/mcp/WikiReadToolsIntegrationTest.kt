package com.caseymcguiredotcom.mcp

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.ent.EntClient
import jakarta.servlet.Filter
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.web.context.WebApplicationContext

class WikiReadToolsIntegrationTest @Autowired constructor(
  webApplicationContext: WebApplicationContext,
  @Qualifier("springSecurityFilterChain") springSecurityFilterChain: Filter,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val mcp = TestMcpClient(webApplicationContext, springSecurityFilterChain)
  private val testWikis = TestWikis(entClient)

  @Test
  fun `list_wikis returns each wiki's id and name`() {
    val wiki = testWikis.createWiki()

    val result = mcp.callTool("list_wikis")

    assertThat(result.path("wikis").values().map { it.path("id").asInt() to it.path("name").asString() })
      .contains(wiki.id to wiki.name)
  }

  @Test
  fun `list_wikis reaches every wiki by following nextAfterId`() {
    val createdWikiIds = (1..101).map { testWikis.createWiki().id }

    val firstResult = mcp.callTool("list_wikis")
    assertThat(firstResult.path("wikis").size()).isEqualTo(100)
    assertThat(firstResult.path("nextAfterId").isNull).isFalse()

    val listedWikiIds = mutableListOf<Int>()
    var result = firstResult
    while (true) {
      listedWikiIds += result.path("wikis").values().map { it.path("id").asInt() }
      if (result.path("nextAfterId").isNull) {
        break
      }
      result = mcp.callTool("list_wikis", mapOf("afterId" to result.path("nextAfterId").asInt()))
    }

    assertThat(listedWikiIds).containsAll(createdWikiIds)
    assertThat(listedWikiIds).doesNotHaveDuplicates()
  }

  @Test
  fun `get_wiki_tree reports a wiki without a root folder`() {
    val wiki = testWikis.createWiki()

    val error = mcp.callToolExpectingError("get_wiki_tree", mapOf("wikiId" to wiki.id))

    assertThat(error).contains("No root folder found for wiki ${wiki.id}")
  }

  @Test
  fun `get_wiki_tree nests folders and pages in display order`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val secondPage = testWikis.createPage(root, displayOrder = "c", name = "Second page")
    val folder = testWikis.createFolder(root, displayOrder = "b", name = "Folder")
    val firstPage = testWikis.createPage(root, displayOrder = "a", name = "First page")
    val nestedPage = testWikis.createPage(folder, displayOrder = "a", name = "Nested page")

    val tree = mcp.callTool("get_wiki_tree", mapOf("wikiId" to wiki.id))

    assertThat(tree.path("wikiId").asInt()).isEqualTo(wiki.id)
    assertThat(tree.path("name").asString()).isEqualTo(wiki.name)

    val children = tree.path("children")
    assertThat(children.values().map { Triple(it.path("id").asInt(), it.path("type").asString(), it.path("name").asString()) })
      .containsExactly(
        Triple(firstPage.id, "page", "First page"),
        Triple(folder.id, "folder", "Folder"),
        Triple(secondPage.id, "page", "Second page"),
      )

    val nestedChildren = children.path(1).path("children")
    assertThat(nestedChildren.values().map { it.path("id").asInt() to it.path("name").asString() })
      .containsExactly(nestedPage.id to "Nested page")
  }

  @Test
  fun `get_wiki_tree leaves page content out`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    testWikis.createPage(root, content = "the page body")

    val tree = mcp.callTool("get_wiki_tree", mapOf("wikiId" to wiki.id))

    assertThat(tree.toString()).doesNotContain("the page body")
  }

  @Test
  fun `get_wiki_tree reports a wiki that does not exist`() {
    val error = mcp.callToolExpectingError("get_wiki_tree", mapOf("wikiId" to -1))

    assertThat(error).contains("Wiki -1 not found")
  }

  @Test
  fun `get_page returns the page's name, content and place in the wiki`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val page = testWikis.createPage(root, name = "Notes", content = "# Heading\n\nSome text")

    val result = mcp.callTool("get_page", mapOf("pageId" to page.id))

    assertThat(result.path("id").asInt()).isEqualTo(page.id)
    assertThat(result.path("name").asString()).isEqualTo("Notes")
    assertThat(result.path("content").asString()).isEqualTo("# Heading\n\nSome text")
    assertThat(result.path("wikiId").asInt()).isEqualTo(wiki.id)
    assertThat(result.path("parentFolderId").asInt()).isEqualTo(root.id)
    assertThat(result.path("updatedAt").asString()).isEqualTo(page.updatedAt.toString())
  }

  @Test
  fun `get_page reports a page that does not exist`() {
    val error = mcp.callToolExpectingError("get_page", mapOf("pageId" to -1))

    assertThat(error).contains("Page -1 not found")
  }
}
