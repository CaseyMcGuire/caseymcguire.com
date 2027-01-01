package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import tools.jackson.databind.JsonNode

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

  @Test
  fun `move_item moves a page to directly after an item in another folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, displayOrder = "n", name = "Folder")
    val firstPage = testWikis.createPage(folder, displayOrder = "n", name = "First")
    testWikis.createPage(folder, displayOrder = "p", name = "Second")
    val page = testWikis.createPage(root, displayOrder = "p", name = "Moved")

    val result = mcp.callTool(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id),
        "destinationFolderId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        "afterItemId" to globalIdCodec.encode(GqlWikiPage::class, firstPage.id),
      ),
    )

    assertThat(result.path("id").asString()).isEqualTo(globalIdCodec.encode(GqlWikiPage::class, page.id))
    assertThat(result.path("type").asString()).isEqualTo("page")
    assertThat(result.path("parentFolderId").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, folder.id))
    assertThat(fetchNamesInTopLevelFolder(folder)).containsExactly("First", "Moved", "Second")
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Folder")
  }

  @Test
  fun `move_item puts an item first at the top level when no folder or item to follow is given`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, displayOrder = "n", name = "Folder")
    testWikis.createPage(root, displayOrder = "p", name = "Existing")
    val page = testWikis.createPage(folder, name = "Moved")

    val result = mcp.callTool("move_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id)))

    assertThat(result.path("parentFolderId").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, root.id))
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Moved", "Folder", "Existing")
  }

  @Test
  fun `move_item reorders an item inside its folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, displayOrder = "n", name = "Moved")
    val secondPage = testWikis.createPage(root, displayOrder = "p", name = "Second")
    val thirdPage = testWikis.createPage(root, displayOrder = "r", name = "Third")

    mcp.callTool(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id),
        "afterItemId" to globalIdCodec.encode(GqlWikiPage::class, thirdPage.id),
      ),
    )
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Second", "Third", "Moved")

    mcp.callTool(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id),
        "afterItemId" to globalIdCodec.encode(GqlWikiPage::class, secondPage.id),
      ),
    )
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Second", "Moved", "Third")
  }

  @Test
  fun `move_item makes room when the first item's position leaves none before it`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    testWikis.createPage(root, displayOrder = "a", name = "First")
    testWikis.createFolder(root, displayOrder = "b", name = "Folder")
    val page = testWikis.createPage(root, displayOrder = "c", name = "Moved")

    mcp.callTool("move_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id)))

    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Moved", "First", "Folder")
  }

  @Test
  fun `move_item moves a folder and what is in it into another folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val destination = testWikis.createFolder(root, displayOrder = "n", name = "Destination")
    val folder = testWikis.createFolder(root, displayOrder = "p", name = "Moved")
    val pageInFolder = testWikis.createPage(folder)

    val result = mcp.callTool(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        "destinationFolderId" to globalIdCodec.encode(GqlWikiFolder::class, destination.id),
      ),
    )

    assertThat(result.path("type").asString()).isEqualTo("folder")
    assertThat(result.path("parentFolderId").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, destination.id))
    assertThat(fetchNamesInTopLevelFolder(destination)).containsExactly("Moved")
    assertThat(fetchTopLevelNames(root.wikiId)).containsExactly("Destination")
    assertThat(testWikis.findPage(pageInFolder.id)?.parentFolderId).isEqualTo(folder.id)
  }

  @Test
  fun `move_item reports an item to follow that is not in the destination folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)
    val pageInFolder = testWikis.createPage(folder)
    val page = testWikis.createPage(root, displayOrder = "b")

    val error = mcp.callToolExpectingError(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id),
        "afterItemId" to globalIdCodec.encode(GqlWikiPage::class, pageInFolder.id),
      ),
    )

    assertThat(error).contains("The item to place it after is not in the destination folder")
    assertThat(testWikis.findPage(page.id)).isEqualTo(page)
  }

  @Test
  fun `move_item reports an item that is placed after itself`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)

    val error = mcp.callToolExpectingError(
      "move_item",
      mapOf("itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "afterItemId" to globalIdCodec.encode(GqlWikiPage::class, page.id)),
    )

    assertThat(error).contains("An item cannot be placed after itself")
  }

  @Test
  fun `move_item reports a destination folder that belongs to another wiki`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val otherRoot = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)

    val error = mcp.callToolExpectingError(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id),
        "destinationFolderId" to globalIdCodec.encode(GqlWikiFolder::class, otherRoot.id),
      ),
    )

    assertThat(error).contains("Folder ${globalIdCodec.encode(GqlWikiFolder::class, otherRoot.id)} belongs to another wiki")
    assertThat(testWikis.findPage(page.id)?.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `move_item reports a folder that is moved into itself`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)

    val error = mcp.callToolExpectingError(
      "move_item",
      mapOf(
        "itemId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        "destinationFolderId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      ),
    )

    assertThat(error).contains("A folder cannot be moved into itself or into a folder inside it")
    assertThat(testWikis.findFolder(folder.id)?.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `move_item reports an item or a destination folder that does not exist`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root)
    val missingPageId = globalIdCodec.encode(GqlWikiPage::class, -1)
    val missingFolderId = globalIdCodec.encode(GqlWikiFolder::class, -1)

    val pageError = mcp.callToolExpectingError("move_item", mapOf("itemId" to missingPageId))
    val folderError = mcp.callToolExpectingError("move_item", mapOf("itemId" to missingFolderId))
    val destinationError = mcp.callToolExpectingError(
      "move_item",
      mapOf("itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id), "destinationFolderId" to missingFolderId),
    )

    assertThat(pageError).contains("Page $missingPageId not found")
    assertThat(folderError).contains("Folder $missingFolderId not found")
    assertThat(destinationError).contains("Folder $missingFolderId not found")
  }

  @Test
  fun `move_item reports an id that is neither a page's nor a folder's`() {
    val wiki = testWikis.createWiki()

    val error = mcp.callToolExpectingError("move_item", mapOf("itemId" to globalIdCodec.encode(GqlWiki::class, wiki.id)))

    assertThat(error).contains("${globalIdCodec.encode(GqlWiki::class, wiki.id)} is not a page or folder id")
  }

  @Test
  fun `delete_item deletes a page and returns its summary`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(root, name = "Notes")

    val result = mcp.callTool("delete_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiPage::class, page.id)))

    assertThat(result.path("id").asString()).isEqualTo(globalIdCodec.encode(GqlWikiPage::class, page.id))
    assertThat(result.path("type").asString()).isEqualTo("page")
    assertThat(result.path("name").asString()).isEqualTo("Notes")
    assertThat(testWikis.findPage(page.id)).isNull()
  }

  @Test
  fun `delete_item deletes an empty folder and returns its summary`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root, name = "Drafts")

    val result = mcp.callTool("delete_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id)))

    assertThat(result.path("id").asString()).isEqualTo(globalIdCodec.encode(GqlWikiFolder::class, folder.id))
    assertThat(result.path("type").asString()).isEqualTo("folder")
    assertThat(result.path("name").asString()).isEqualTo("Drafts")
    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `delete_item reports a folder that still has something in it`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(root)
    val page = testWikis.createPage(folder)

    val error = mcp.callToolExpectingError("delete_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiFolder::class, folder.id)))

    assertThat(error).contains("A folder that still has pages or folders in it cannot be deleted")
    assertThat(testWikis.findFolder(folder.id)).isNotNull()
    assertThat(testWikis.findPage(page.id)).isNotNull()
  }

  @Test
  fun `delete_item reports a wiki's root folder`() {
    val root = testWikis.createRootFolder(testWikis.createWiki())

    val error = mcp.callToolExpectingError("delete_item", mapOf("itemId" to globalIdCodec.encode(GqlWikiFolder::class, root.id)))

    assertThat(error).contains("A wiki's root folder cannot be deleted")
    assertThat(testWikis.findFolder(root.id)).isNotNull()
  }

  @Test
  fun `delete_item reports an item that does not exist`() {
    val missingPageId = globalIdCodec.encode(GqlWikiPage::class, -1)
    val missingFolderId = globalIdCodec.encode(GqlWikiFolder::class, -1)

    val pageError = mcp.callToolExpectingError("delete_item", mapOf("itemId" to missingPageId))
    val folderError = mcp.callToolExpectingError("delete_item", mapOf("itemId" to missingFolderId))

    assertThat(pageError).contains("Page $missingPageId not found")
    assertThat(folderError).contains("Folder $missingFolderId not found")
  }

  private fun fetchTopLevelNames(wikiId: Int): List<String> {
    return fetchTopLevelNodes(wikiId).map { it.path("name").asString() }
  }

  private fun fetchNamesInTopLevelFolder(folder: WikiFolder): List<String> {
    val folderNode = fetchTopLevelNodes(folder.wikiId)
      .first { it.path("id").asString() == globalIdCodec.encode(GqlWikiFolder::class, folder.id) }

    return folderNode.path("children").values().map { it.path("name").asString() }
  }

  /** The wiki's top-level items, in the order get_wiki_tree lists them. */
  private fun fetchTopLevelNodes(wikiId: Int): List<JsonNode> {
    return mcp.callTool("get_wiki_tree", mapOf("wikiId" to globalIdCodec.encode(GqlWiki::class, wikiId)))
      .path("children")
      .values()
      .toList()
  }
}
