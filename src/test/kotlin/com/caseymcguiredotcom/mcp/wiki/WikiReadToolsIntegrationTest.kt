package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class WikiReadToolsIntegrationTest @Autowired constructor(
  private val mcp: TestMcpClient,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

  @Test
  fun `list_wikis returns each wiki's id and name`() {
    val wiki = testWikis.createWiki()

    val result = mcp.callTool("list_wikis")

    assertThat(result.path("wikis").values().map { it.path("id").asString() to it.path("name").asString() })
      .contains(encodeWikiId(wiki.id) to wiki.name)
  }

  @Test
  fun `list_wikis reaches every wiki by following nextAfterId`() {
    val createdWikiIds = (1..101).map { encodeWikiId(testWikis.createWiki().id) }

    val firstResult = mcp.callTool("list_wikis")
    assertThat(firstResult.path("wikis").size()).isEqualTo(100)
    assertThat(firstResult.path("nextAfterId").isNull).isFalse()

    val listedWikiIds = mutableListOf<String>()
    var result = firstResult
    while (true) {
      listedWikiIds += result.path("wikis").values().map { it.path("id").asString() }
      if (result.path("nextAfterId").isNull) {
        break
      }
      result = mcp.callTool("list_wikis", mapOf("afterId" to result.path("nextAfterId").asString()))
    }

    assertThat(listedWikiIds).containsAll(createdWikiIds)
    assertThat(listedWikiIds).doesNotHaveDuplicates()
  }

  @Test
  fun `list_wikis reports an afterId that is not a wiki's id`() {
    val error = mcp.callToolExpectingError("list_wikis", mapOf("afterId" to encodePageId(1)))

    assertThat(error).contains("${encodePageId(1)} is not a wiki id")
  }

  @Test
  fun `get_wiki_tree reports a wiki without a root folder`() {
    val wiki = testWikis.createWiki()

    val error = mcp.callToolExpectingError("get_wiki_tree", mapOf("wikiId" to encodeWikiId(wiki.id)))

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

    val tree = mcp.callTool("get_wiki_tree", mapOf("wikiId" to encodeWikiId(wiki.id)))

    assertThat(tree.path("wikiId").asString()).isEqualTo(encodeWikiId(wiki.id))
    assertThat(tree.path("name").asString()).isEqualTo(wiki.name)

    val children = tree.path("children")
    assertThat(children.values().map { Triple(it.path("id").asString(), it.path("type").asString(), it.path("name").asString()) })
      .containsExactly(
        Triple(encodePageId(firstPage.id), "page", "First page"),
        Triple(encodeFolderId(folder.id), "folder", "Folder"),
        Triple(encodePageId(secondPage.id), "page", "Second page"),
      )

    val nestedChildren = children.path(1).path("children")
    assertThat(nestedChildren.values().map { it.path("id").asString() to it.path("name").asString() })
      .containsExactly(encodePageId(nestedPage.id) to "Nested page")
  }

  @Test
  fun `get_wiki_tree leaves page content out`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    testWikis.createPage(root, content = "the page body")

    val tree = mcp.callTool("get_wiki_tree", mapOf("wikiId" to encodeWikiId(wiki.id)))

    assertThat(tree.toString()).doesNotContain("the page body")
  }

  @Test
  fun `get_wiki_tree reports a wiki that does not exist`() {
    val missingWikiId = encodeWikiId(-1)

    val error = mcp.callToolExpectingError("get_wiki_tree", mapOf("wikiId" to missingWikiId))

    assertThat(error).contains("Wiki $missingWikiId not found")
  }

  @Test
  fun `get_page returns the page's name, content and place in the wiki`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val page = testWikis.createPage(root, name = "Notes", content = "# Heading\n\nSome text")

    val result = mcp.callTool("get_page", mapOf("pageId" to encodePageId(page.id)))

    assertThat(result.path("id").asString()).isEqualTo(encodePageId(page.id))
    assertThat(result.path("name").asString()).isEqualTo("Notes")
    assertThat(result.path("content").asString()).isEqualTo("# Heading\n\nSome text")
    assertThat(result.path("wikiId").asString()).isEqualTo(encodeWikiId(wiki.id))
    assertThat(result.path("parentFolderId").asString()).isEqualTo(encodeFolderId(root.id))
    assertThat(result.path("updatedAt").asString()).isEqualTo(page.updatedAt.toString())
  }

  @Test
  fun `get_page reports a page that does not exist`() {
    val missingPageId = encodePageId(-1)

    val error = mcp.callToolExpectingError("get_page", mapOf("pageId" to missingPageId))

    assertThat(error).contains("Page $missingPageId not found")
  }

  @Test
  fun `get_page reports an id that is a folder's or is not an id at all`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())

    val folderIdError = mcp.callToolExpectingError("get_page", mapOf("pageId" to encodeFolderId(root.id)))
    val malformedIdError = mcp.callToolExpectingError("get_page", mapOf("pageId" to "not-an-id"))

    assertThat(folderIdError).contains("${encodeFolderId(root.id)} is not a page id")
    assertThat(malformedIdError).contains("not-an-id is not a page id")
  }
}
