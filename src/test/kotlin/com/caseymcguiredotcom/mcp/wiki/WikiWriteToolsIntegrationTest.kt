package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class WikiWriteToolsIntegrationTest @Autowired constructor(
  private val mcp: TestMcpClient,
  private val globalIdCodec: GlobalIdCodec,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

  @Test
  fun `create_wiki creates a wiki that pages can be added to`() {
    val name = testWikis.generateWikiName()

    val wiki = mcp.callTool("create_wiki", mapOf("name" to name))
    val wikiId = globalIdCodec.decodeOrNull(wiki.path("id").asString(), GqlWiki::class)!!
    val page = mcp.callTool("create_page", mapOf("wikiId" to wiki.path("id").asString(), "name" to "First page"))

    assertThat(wiki.path("name").asString()).isEqualTo(name)
    assertThat(testWikis.fetchWikisNamed(name).map { it.id }).containsExactly(wikiId)
    assertThat(testWikis.findPage(globalIdCodec.decodeOrNull(page.path("id").asString(), GqlWikiPage::class)!!)?.wikiId).isEqualTo(wikiId)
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

    val topLevelFolder = mcp.callTool("create_folder", mapOf("wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id), "name" to "Top"))
    val topLevelFolderId = globalIdCodec.decodeOrNull(topLevelFolder.path("id").asString(), GqlWikiFolder::class)!!
    val nestedFolder = mcp.callTool(
      "create_folder",
      mapOf("wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id), "name" to "Nested", "parentFolderId" to topLevelFolder.path("id").asString()),
    )

    assertThat(topLevelFolder.path("parentFolderId").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, root.id))
    assertThat(testWikis.findFolder(topLevelFolderId)?.name).isEqualTo("Top")
    assertThat(testWikis.findFolder(globalIdCodec.decodeOrNull(nestedFolder.path("id").asString(), GqlWikiFolder::class)!!)?.parentFolderId)
      .isEqualTo(topLevelFolderId)
  }

  @Test
  fun `create_folder reports a wiki that does not exist`() {
    val missingWikiId = globalIdCodec.encode(GqlWiki::class, -1)

    val error = mcp.callToolExpectingError("create_folder", mapOf("wikiId" to missingWikiId, "name" to "Folder"))

    assertThat(error).contains("Wiki $missingWikiId not found")
  }

  @Test
  fun `create_folder reports a parent folder that does not exist`() {
    val wiki = testWikis.createWiki()
    testWikis.createRootFolder(wiki)
    val missingFolderId = globalIdCodec.encode(GqlWikiFolder::class, -1)

    val error = mcp.callToolExpectingError(
      "create_folder",
      mapOf("wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id), "name" to "Folder", "parentFolderId" to missingFolderId),
    )

    assertThat(error).contains("Folder $missingFolderId not found")
  }

  @Test
  fun `create_page creates a page with its content in the given folder`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val folder = testWikis.createFolder(root)

    val result = mcp.callTool(
      "create_page",
      mapOf(
        "wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id),
        "name" to "Notes",
        "content" to "# Heading",
        "parentFolderId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      ),
    )

    val page = checkNotNull(testWikis.findPage(globalIdCodec.decodeOrNull(result.path("id").asString(), GqlWikiPage::class)!!))
    assertThat(page.name).isEqualTo("Notes")
    assertThat(page.content).isEqualTo("# Heading")
    assertThat(page.parentFolderId).isEqualTo(folder.id)
    assertThat(result.path("parentFolderId").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, folder.id))
  }

  @Test
  fun `create_page creates an empty page at the top level when no content or folder is given`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)

    val result = mcp.callTool("create_page", mapOf("wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id), "name" to "Notes"))

    val page = checkNotNull(testWikis.findPage(globalIdCodec.decodeOrNull(result.path("id").asString(), GqlWikiPage::class)!!))
    assertThat(page.content).isEmpty()
    assertThat(page.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `create_page reports a wiki that does not exist`() {
    val missingWikiId = globalIdCodec.encode(GqlWiki::class, -1)

    val error = mcp.callToolExpectingError("create_page", mapOf("wikiId" to missingWikiId, "name" to "Notes"))

    assertThat(error).contains("Wiki $missingWikiId not found")
  }

  @Test
  fun `create_page reports a folder that belongs to another wiki`() {
    val wiki = testWikis.createWiki()
    val root = testWikis.createRootFolder(wiki)
    val otherRoot = testWikis.createRootFolder(testWikis.createWiki())

    val error = mcp.callToolExpectingError(
      "create_page",
      mapOf(
        "wikiId" to globalIdCodec.encode(GqlWiki::class, wiki.id),
        "name" to "Notes",
        "parentFolderId" to globalIdCodec.encode(GqlWikiFolder::class, otherRoot.id),
      ),
    )

    assertThat(error).isNotBlank()
    assertThat(testWikis.fetchPagesIn(root)).isEmpty()
    assertThat(testWikis.fetchPagesIn(otherRoot)).isEmpty()
  }

  @Test
  fun `update_page changes only what it is given`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, name = "Notes", content = "content")

    mcp.callTool("update_page", mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "name" to "Renamed"))
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("Renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("content")

    mcp.callTool("update_page", mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "content" to "edited"))
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("Renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("edited")
  }

  @Test
  fun `update_page reports a call that gives neither a name nor content`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)

    val error = mcp.callToolExpectingError("update_page", mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id)))

    assertThat(error).contains("Give a name, content, or both")
  }

  @Test
  fun `update_page reports a page that does not exist`() {
    val missingPageId = globalIdCodec.encode(GqlWikiPage::class, -1)

    val error = mcp.callToolExpectingError("update_page", mapOf("pageId" to missingPageId, "content" to "edited"))

    assertThat(error).contains("Page $missingPageId not found")
  }

  @Test
  fun `replace_text_in_page replaces a passage that occurs once`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, content = "one two three")

    mcp.callTool(
      "replace_text_in_page",
      mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "oldText" to "two", "newText" to "2"),
    )

    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one 2 three")
  }

  @Test
  fun `replace_text_in_page reports text that is missing or occurs more than once`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, content = "one two two")

    val missingError = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "oldText" to "four", "newText" to "4"),
    )
    val repeatedError = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "oldText" to "two", "newText" to "2"),
    )

    assertThat(missingError).contains("not found in the page")
    assertThat(repeatedError).contains("occurs 2 times")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one two two")
  }

  @Test
  fun `replace_text_in_page reports a page that does not exist`() {
    val missingPageId = globalIdCodec.encode(GqlWikiPage::class, -1)

    val error = mcp.callToolExpectingError(
      "replace_text_in_page",
      mapOf("pageId" to missingPageId, "oldText" to "a", "newText" to "b"),
    )

    assertThat(error).contains("Page $missingPageId not found")
  }
}
