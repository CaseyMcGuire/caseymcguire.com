package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.db.models.wiki.WikiNodeType
import com.caseymcguiredotcom.db.models.wiki.WikiTreeFolder
import com.caseymcguiredotcom.db.models.wiki.WikiTreePage
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.query.WikiGlobalId
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.result.EntTargetAbsentException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class WikiServiceIntegrationTest @Autowired constructor(
  private val wikiService: WikiService,
  private val testUsers: TestUsers,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

  @BeforeEach
  fun logInAsAdmin() {
    testUsers.logInAsAdmin()
  }

  @Test
  fun `creates a page in a folder of its own wiki`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()

    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)

    assertThat(page.wikiId).isEqualTo(wiki.id)
    assertThat(page.parentFolderId).isEqualTo(rootFolder.id)
  }

  @Test
  fun `rejects a new page whose folder belongs to another wiki`() {
    val (wiki, _) = createWikiWithRootFolder()
    val (otherWiki, otherRootFolder) = createWikiWithRootFolder()

    assertThatThrownBy { wikiService.createWikiPage(wiki.id, "page", otherRootFolder.id) }
      .isInstanceOf(InvalidInputException::class.java)

    assertThat(wikiService.getChildrenOfRootFolder(wiki.id)).isEmpty()
    assertThat(wikiService.getChildrenOfRootFolder(otherWiki.id)).isEmpty()
  }

  @Test
  fun `moves a page to another folder of its own wiki`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", rootFolder.id)
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)

    val movedPage = wikiService.movePage(wiki.id, page.id, folder.id, null, null)

    assertThat(movedPage.wikiId).isEqualTo(wiki.id)
    assertThat(movedPage.parentFolderId).isEqualTo(folder.id)
  }

  @Test
  fun `rejects moving a page into a folder of another wiki`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val (otherWiki, otherRootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)

    assertThatThrownBy { wikiService.movePage(wiki.id, page.id, otherRootFolder.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
    assertThatThrownBy { wikiService.movePage(otherWiki.id, page.id, otherRootFolder.id, null, null) }
      .hasMessageContaining("No page with ID: ${page.id}")

    assertThat(wikiService.getWikiPageById(page.id)?.parentFolderId).isEqualTo(rootFolder.id)
    assertThat(wikiService.getChildrenOfRootFolder(otherWiki.id)).isEmpty()
  }

  @Test
  fun `finds a wiki by id and by name`() {
    val (wiki, _) = createWikiWithRootFolder()

    assertThat(wikiService.getWikiById(wiki.id)).isEqualTo(wiki)
    assertThat(wikiService.getWikiByName(wiki.name)).isEqualTo(wiki)
  }

  @Test
  fun `returns null for a wiki, a page or a folder that does not exist`() {
    assertThat(wikiService.getWikiById(Int.MAX_VALUE)).isNull()
    assertThat(wikiService.getWikiByName("wiki-${UUID.randomUUID()}")).isNull()
    assertThat(wikiService.getWikiPageById(Int.MAX_VALUE)).isNull()
    assertThat(wikiService.getFolderById(Int.MAX_VALUE)).isNull()
    assertThat(wikiService.getRootFolderByWikiId(Int.MAX_VALUE)).isNull()
  }

  @Test
  fun `lists wikis newest first and pages back from an id`() {
    val (oldestWiki, _) = createWikiWithRootFolder()
    val (middleWiki, _) = createWikiWithRootFolder()
    val (newestWiki, _) = createWikiWithRootFolder()

    val newestTwo = wikiService.getWikis(afterId = null, num = 2)
    val beforeMiddle = wikiService.getWikis(afterId = middleWiki.id, num = 1)

    assertThat(newestTwo).containsExactly(newestWiki, middleWiki)
    assertThat(beforeMiddle).containsExactly(oldestWiki)
  }

  @Test
  fun `finds a page, a folder and a wiki's root folder`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", rootFolder.id)
    val page = wikiService.createWikiPage(wiki.id, "page", folder.id)

    assertThat(wikiService.getWikiPageById(page.id)).isEqualTo(page)
    assertThat(wikiService.getFolderById(folder.id)).isEqualTo(folder)
    assertThat(wikiService.getRootFolderByWikiId(wiki.id)).isEqualTo(rootFolder)
    assertThat(rootFolder.isRoot).isTrue()
    assertThat(folder.isRoot).isFalse()
  }

  @Test
  fun `lists a folder's folders and pages together in display order`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val firstFolder = wikiService.createWikiFolder(wiki.id, "first folder", rootFolder.id)
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)
    val secondFolder = wikiService.createWikiFolder(wiki.id, "second folder", rootFolder.id)

    val children = wikiService.getChildrenOfRootFolder(wiki.id)

    assertThat(children).containsExactly(
      firstFolder.toWikiNode(),
      page.toWikiNode(),
      secondFolder.toWikiNode(),
    )
  }

  @Test
  fun `groups children by parent folder and includes a folder with none`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", rootFolder.id)
    val emptyFolder = wikiService.createWikiFolder(wiki.id, "empty folder", rootFolder.id)
    val nestedPage = wikiService.createWikiPage(wiki.id, "nested page", folder.id)

    val children = wikiService.getChildrenOfParentFolders(setOf(rootFolder.id, folder.id, emptyFolder.id))

    assertThat(children).containsOnlyKeys(rootFolder.id, folder.id, emptyFolder.id)
    assertThat(children[rootFolder.id]).containsExactly(folder.toWikiNode(), emptyFolder.toWikiNode())
    assertThat(children[folder.id]).containsExactly(nestedPage.toWikiNode())
    assertThat(children[emptyFolder.id]).isEmpty()
  }

  @Test
  fun `creates a page with the content it is given`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()

    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id, content = "# Heading")

    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("# Heading")
  }

  @Test
  fun `updates only the name or only the content of a page when the other is not given`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id, content = "content")

    wikiService.updateWikiPage(page.id, name = "renamed", content = null)
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("content")

    wikiService.updateWikiPage(page.id, name = null, content = "edited")
    assertThat(testWikis.findPage(page.id)?.name).isEqualTo("renamed")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("edited")
  }

  @Test
  fun `replaces a passage that occurs once in a page`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id, content = "one two three")

    val editedPage = wikiService.replaceTextInWikiPage(page.id, oldText = "two", newText = "2")

    assertThat(editedPage.content).isEqualTo("one 2 three")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one 2 three")
  }

  @Test
  fun `refuses to replace text that is not in the page, occurs more than once, or is empty`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id, content = "one two two")

    assertThatThrownBy { wikiService.replaceTextInWikiPage(page.id, oldText = "four", newText = "4") }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessageContaining("not found")
    assertThatThrownBy { wikiService.replaceTextInWikiPage(page.id, oldText = "two", newText = "2") }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessageContaining("occurs 2 times")
    assertThatThrownBy { wikiService.replaceTextInWikiPage(page.id, oldText = "", newText = "x") }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessageContaining("cannot be empty")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("one two two")
  }

  @Test
  fun `refuses to replace text whose matches in the page overlap`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id, content = "### Heading")

    assertThatThrownBy { wikiService.replaceTextInWikiPage(page.id, oldText = "##", newText = "=") }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessageContaining("occurs 2 times")
    assertThat(testWikis.findPage(page.id)?.content).isEqualTo("### Heading")
  }

  @Test
  fun `refuses to replace text in a page that does not exist`() {
    assertThatThrownBy { wikiService.replaceTextInWikiPage(-1, oldText = "a", newText = "b") }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `the wiki tree nests each folder's folders and pages in display order`() {
    val wiki = testWikis.createWiki()
    val rootFolder = testWikis.createRootFolder(wiki)
    val secondPage = testWikis.createPage(rootFolder, displayOrder = "c")
    val folder = testWikis.createFolder(rootFolder, displayOrder = "b")
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "a")
    val nestedFolder = testWikis.createFolder(folder, displayOrder = "b")
    val nestedPage = testWikis.createPage(folder, displayOrder = "a")

    assertThat(wikiService.getWikiTree(wiki.id)).containsExactly(
      WikiTreePage(firstPage),
      WikiTreeFolder(
        folder = folder,
        children = listOf(
          WikiTreePage(nestedPage),
          WikiTreeFolder(folder = nestedFolder, children = emptyList()),
        ),
      ),
      WikiTreePage(secondPage),
    )
  }

  @Test
  fun `the wiki tree leaves out other wikis' folders and pages`() {
    val wiki = testWikis.createWiki()
    val rootFolder = testWikis.createRootFolder(wiki)
    val page = testWikis.createPage(rootFolder)
    val otherRootFolder = testWikis.createRootFolder(testWikis.createWiki())
    testWikis.createPage(otherRootFolder)

    assertThat(wikiService.getWikiTree(wiki.id)).containsExactly(WikiTreePage(page))
  }

  @Test
  fun `an anonymous viewer can read a wiki, its folders and its pages`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)
    SecurityContextHolder.clearContext()

    assertThat(wikiService.getWikiById(wiki.id)).isEqualTo(wiki)
    assertThat(wikiService.getWikis(afterId = null, num = 1)).containsExactly(wiki)
    assertThat(wikiService.getRootFolderByWikiId(wiki.id)).isEqualTo(rootFolder)
    assertThat(wikiService.getWikiPageById(page.id)).isEqualTo(page)
    assertThat(wikiService.getChildrenOfRootFolder(wiki.id)).containsExactly(page.toWikiNode())
  }

  @Test
  fun `creates a wiki with a root folder`() {
    val name = testWikis.generateWikiName()

    val wiki = wikiService.createWiki(name)

    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id)!!
    assertThat(wiki.name).isEqualTo(name)
    assertThat(rootFolder.isRoot).isTrue()
    assertThat(rootFolder.parentFolderId).isNull()
    assertThat(rootFolder.displayOrder).isEqualTo("a")
  }

  @Test
  fun `rejects a second wiki with the same name`() {
    val (wiki, _) = createWikiWithRootFolder()

    assertThatThrownBy { wikiService.createWiki(wiki.name) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Wiki with name \"${wiki.name}\" already exists")
    assertThat(testWikis.fetchWikisNamed(wiki.name)).containsExactly(wiki)
  }

  @Test
  fun `puts new folders and pages one after another in display order`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()

    val firstFolder = wikiService.createWikiFolder(wiki.id, "first folder", rootFolder.id)
    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)
    val secondFolder = wikiService.createWikiFolder(wiki.id, "second folder", rootFolder.id)

    assertThat(listOf(firstFolder.displayOrder, page.displayOrder, secondFolder.displayOrder))
      .containsExactly("n", "o", "p")
  }

  @Test
  fun `creates a folder and a page in the root folder when no folder is given`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()

    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)

    assertThat(folder.parentFolderId).isEqualTo(rootFolder.id)
    assertThat(folder.wikiId).isEqualTo(wiki.id)
    assertThat(page.parentFolderId).isEqualTo(rootFolder.id)
  }

  @Test
  fun `a new page starts empty`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()

    val page = wikiService.createWikiPage(wiki.id, "page", rootFolder.id)

    assertThat(page.name).isEqualTo("page")
    assertThat(page.content).isEmpty()
    assertThat(page.updatedAt).isEqualTo(page.createdAt)
  }

  @Test
  fun `rejects a new folder whose parent belongs to another wiki`() {
    val (wiki, _) = createWikiWithRootFolder()
    val (otherWiki, otherRootFolder) = createWikiWithRootFolder()

    assertThatThrownBy { wikiService.createWikiFolder(wiki.id, "folder", otherRootFolder.id) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Folder ${otherRootFolder.id} does not belong to wiki ${wiki.id}")
    assertThat(wikiService.getChildrenOfRootFolder(otherWiki.id)).isEmpty()
  }

  @Test
  fun `fails to create a folder or a page in a folder that does not exist`() {
    val (wiki, _) = createWikiWithRootFolder()

    assertThatThrownBy { wikiService.createWikiFolder(wiki.id, "folder", Int.MAX_VALUE) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThatThrownBy { wikiService.createWikiPage(wiki.id, "page", Int.MAX_VALUE) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `gives pages created at the same time in one folder different positions`() {
    val (wiki, rootFolder) = createWikiWithRootFolder()
    val admin = testUsers.createUser(role = Role.ADMIN)
    val executor = Executors.newFixedThreadPool(8)

    val pages = try {
      List(8) { index ->
        executor.submit(
          Callable {
            testUsers.logInAs(admin)
            wikiService.createWikiPage(wiki.id, "page $index", rootFolder.id)
          }
        )
      }.map { it.get() }
    } finally {
      executor.shutdown()
    }

    assertThat(pages.map { it.displayOrder }).doesNotHaveDuplicates()
  }

  @Test
  fun `edits a page's name and content and moves its updated-at forward`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    val editedPage = wikiService.updateWikiPage(page.id, "new name", "new content")

    assertThat(editedPage.name).isEqualTo("new name")
    assertThat(editedPage.content).isEqualTo("new content")
    assertThat(editedPage.updatedAt).isAfter(page.updatedAt)
    assertThat(wikiService.getWikiPageById(page.id)).isEqualTo(editedPage)
  }

  @Test
  fun `renames a page without touching its content or its updated-at`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    val renamedPage = wikiService.updateWikiPageName(page.id, "new name")

    assertThat(renamedPage).isEqualTo(page.copy(name = "new name"))
  }

  @Test
  fun `renames a folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)

    val renamedFolder = wikiService.updateWikiFolderName(folder.id, "new name")

    assertThat(renamedFolder).isEqualTo(folder.copy(name = "new name"))
  }

  @Test
  fun `fails to edit or rename something that does not exist`() {
    assertThatThrownBy { wikiService.updateWikiPage(Int.MAX_VALUE, "name", "content") }
      .isInstanceOf(EntTargetAbsentException::class.java)
    assertThatThrownBy { wikiService.updateWikiPageName(Int.MAX_VALUE, "name") }
      .isInstanceOf(EntTargetAbsentException::class.java)
    assertThatThrownBy { wikiService.updateWikiFolderName(Int.MAX_VALUE, "name") }
      .isInstanceOf(EntTargetAbsentException::class.java)
  }

  @Test
  fun `deletes a page`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    wikiService.deletePage(page.id)

    assertThat(testWikis.findPage(page.id)).isNull()
  }

  @Test
  fun `fails to delete a page that does not exist`() {
    assertThatThrownBy { wikiService.deletePage(Int.MAX_VALUE) }
      .isInstanceOf(IllegalStateException::class.java)
      .hasMessage("No page with id: ${Int.MAX_VALUE}")
  }

  @Test
  fun `deletes an empty folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)

    wikiService.deleteFolder(folder.id)

    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `deleting a folder that does not exist does nothing`() {
    wikiService.deleteFolder(Int.MAX_VALUE)
  }

  @Test
  fun `refuses to delete a wiki's root folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())

    assertThatThrownBy { wikiService.deleteFolder(rootFolder.id) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("A wiki's root folder cannot be deleted")
    assertThat(testWikis.findFolder(rootFolder.id)).isEqualTo(rootFolder)
  }

  @Test
  fun `refuses to delete a folder that still has something in it`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)
    testWikis.createPage(folder)

    assertThatThrownBy { wikiService.deleteFolder(folder.id) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("A folder that still has pages or folders in it cannot be deleted")
    assertThat(testWikis.findFolder(folder.id)).isEqualTo(folder)
  }

  @Test
  fun `moves a page between two siblings`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "a")
    val secondPage = testWikis.createPage(rootFolder, displayOrder = "b")
    val folder = testWikis.createFolder(rootFolder, displayOrder = "c")
    val movedPage = testWikis.createPage(folder)

    wikiService.movePage(
      wikiId = rootFolder.wikiId,
      pageId = movedPage.id,
      destinationFolderId = rootFolder.id,
      beforeSiblingId = WikiGlobalId(WikiNodeType.PAGE, firstPage.id),
      afterSiblingId = WikiGlobalId(WikiNodeType.PAGE, secondPage.id),
    )

    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.type to it.id }).containsExactly(
      WikiNodeType.PAGE to firstPage.id,
      WikiNodeType.PAGE to movedPage.id,
      WikiNodeType.PAGE to secondPage.id,
      WikiNodeType.FOLDER to folder.id,
    )
  }

  @Test
  fun `moves a page above a first sibling whose position leaves no room before it`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "a")
    val folder = testWikis.createFolder(rootFolder, displayOrder = "b")
    val movedPage = testWikis.createPage(rootFolder, displayOrder = "c")

    wikiService.movePage(
      wikiId = rootFolder.wikiId,
      pageId = movedPage.id,
      destinationFolderId = rootFolder.id,
      beforeSiblingId = null,
      afterSiblingId = WikiGlobalId(WikiNodeType.PAGE, firstPage.id),
    )

    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.type to it.id }).containsExactly(
      WikiNodeType.PAGE to movedPage.id,
      WikiNodeType.PAGE to firstPage.id,
      WikiNodeType.FOLDER to folder.id,
    )
    assertThat(wikiService.getWikiPageById(firstPage.id)?.updatedAt).isEqualTo(firstPage.updatedAt)
  }

  @Test
  fun `moves a folder between two siblings whose positions leave no room between them`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "y")
    val secondPage = testWikis.createPage(rootFolder, displayOrder = "z")
    val thirdPage = testWikis.createPage(rootFolder, displayOrder = "za")
    val movedFolder = testWikis.createFolder(rootFolder, displayOrder = "zb")

    wikiService.moveFolder(
      wikiId = rootFolder.wikiId,
      folderId = movedFolder.id,
      destinationFolderId = rootFolder.id,
      beforeSiblingId = WikiGlobalId(WikiNodeType.PAGE, secondPage.id),
      afterSiblingId = WikiGlobalId(WikiNodeType.PAGE, thirdPage.id),
    )

    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.type to it.id }).containsExactly(
      WikiNodeType.PAGE to firstPage.id,
      WikiNodeType.PAGE to secondPage.id,
      WikiNodeType.FOLDER to movedFolder.id,
      WikiNodeType.PAGE to thirdPage.id,
    )
  }

  @Test
  fun `a move that finds room leaves the other positions alone`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "b")
    val movedPage = testWikis.createPage(rootFolder, displayOrder = "c")

    wikiService.movePage(
      wikiId = rootFolder.wikiId,
      pageId = movedPage.id,
      destinationFolderId = rootFolder.id,
      beforeSiblingId = null,
      afterSiblingId = WikiGlobalId(WikiNodeType.PAGE, firstPage.id),
    )

    assertThat(wikiService.getWikiPageById(firstPage.id)?.displayOrder).isEqualTo("b")
    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.id })
      .containsExactly(movedPage.id, firstPage.id)
  }

  @Test
  fun `fails to place a page next to something that is not in the destination folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)
    val pageInFolder = testWikis.createPage(folder)
    val page = testWikis.createPage(rootFolder, displayOrder = "b")

    assertThatThrownBy {
      wikiService.movePage(
        wikiId = rootFolder.wikiId,
        pageId = page.id,
        destinationFolderId = rootFolder.id,
        beforeSiblingId = WikiGlobalId(WikiNodeType.PAGE, pageInFolder.id),
        afterSiblingId = null,
      )
    }
      .isInstanceOf(IllegalStateException::class.java)
      .hasMessageContaining("No node found for before sibling")
  }

  @Test
  fun `fails to place a page between two things that are not next to each other`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val firstPage = testWikis.createPage(rootFolder, displayOrder = "a")
    testWikis.createPage(rootFolder, displayOrder = "b")
    val thirdPage = testWikis.createPage(rootFolder, displayOrder = "c")
    val movedPage = testWikis.createPage(testWikis.createFolder(rootFolder, displayOrder = "d"))

    assertThatThrownBy {
      wikiService.movePage(
        wikiId = rootFolder.wikiId,
        pageId = movedPage.id,
        destinationFolderId = rootFolder.id,
        beforeSiblingId = WikiGlobalId(WikiNodeType.PAGE, firstPage.id),
        afterSiblingId = WikiGlobalId(WikiNodeType.PAGE, thirdPage.id),
      )
    }
      .isInstanceOf(IllegalStateException::class.java)
      .hasMessageContaining("Nodes aren't siblings")
  }

  @Test
  fun `fails to move a page or a folder into a folder that does not exist`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)
    val page = testWikis.createPage(rootFolder, displayOrder = "b")

    assertThatThrownBy { wikiService.movePage(rootFolder.wikiId, page.id, Int.MAX_VALUE, null, null) }
      .isInstanceOf(EntityNotFoundException::class.java)
    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, folder.id, Int.MAX_VALUE, null, null) }
      .isInstanceOf(EntityNotFoundException::class.java)
  }

  @Test
  fun `moves a folder into another folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val destinationFolder = testWikis.createFolder(rootFolder, displayOrder = "a")
    val folder = testWikis.createFolder(rootFolder, displayOrder = "b")

    val movedFolder = wikiService.moveFolder(rootFolder.wikiId, folder.id, destinationFolder.id, null, null)

    assertThat(movedFolder.parentFolderId).isEqualTo(destinationFolder.id)
    assertThat(wikiService.getChildrenOfParentFolders(setOf(destinationFolder.id))[destinationFolder.id])
      .containsExactly(movedFolder.toWikiNode())
  }

  @Test
  fun `refuses to move a folder into itself or into a folder inside it`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)
    val folderInside = testWikis.createFolder(folder)

    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, folder.id, folder.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("A folder cannot be moved into itself or into a folder inside it")
    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, folder.id, folderInside.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("A folder cannot be moved into itself or into a folder inside it")
    assertThat(testWikis.findFolder(folder.id)).isEqualTo(folder)
  }

  @Test
  fun `allows folders three deep and refuses a move that would go deeper`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val secondLevelFolder = testWikis.createFolder(rootFolder, displayOrder = "a")
    val thirdLevelFolder = testWikis.createFolder(secondLevelFolder)
    val folder = testWikis.createFolder(rootFolder, displayOrder = "b")
    val folderWithAFolderInside = testWikis.createFolder(rootFolder, displayOrder = "c")
    testWikis.createFolder(folderWithAFolderInside)

    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, folder.id, thirdLevelFolder.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Folders can be nested at most 3 deep")
    assertThatThrownBy {
      wikiService.moveFolder(rootFolder.wikiId, folderWithAFolderInside.id, secondLevelFolder.id, null, null)
    }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Folders can be nested at most 3 deep")

    val movedFolder = wikiService.moveFolder(rootFolder.wikiId, folder.id, secondLevelFolder.id, null, null)

    assertThat(movedFolder.parentFolderId).isEqualTo(secondLevelFolder.id)
  }

  @Test
  fun `refuses to move a wiki's root folder`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)

    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, rootFolder.id, folder.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("The root folder cannot have a parent folder")
    assertThat(testWikis.findFolder(rootFolder.id)).isEqualTo(rootFolder)
  }

  @Test
  fun `fails to move a folder that is not in the given wiki, and refuses another wiki's folder as the destination`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val folder = testWikis.createFolder(rootFolder)
    val otherWikisRootFolder = testWikis.createRootFolder(testWikis.createWiki())

    assertThatThrownBy {
      wikiService.moveFolder(otherWikisRootFolder.wikiId, folder.id, otherWikisRootFolder.id, null, null)
    }
      .isInstanceOf(EntityNotFoundException::class.java)
      .hasMessage("Folder ${folder.id} not found for wiki ${otherWikisRootFolder.wikiId}")
    assertThatThrownBy { wikiService.moveFolder(rootFolder.wikiId, folder.id, otherWikisRootFolder.id, null, null) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Folder ${otherWikisRootFolder.id} does not belong to wiki ${rootFolder.wikiId}")
    assertThat(testWikis.findFolder(folder.id)).isEqualTo(folder)
  }

  @Test
  fun `moves a page to a position that is counted without the page itself`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val movedPage = testWikis.createPage(rootFolder, displayOrder = "n")
    val folder = testWikis.createFolder(rootFolder, displayOrder = "p")
    val lastPage = testWikis.createPage(rootFolder, displayOrder = "r")

    wikiService.movePageToPosition(movedPage.id, rootFolder.id, 1)

    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.type to it.id }).containsExactly(
      WikiNodeType.FOLDER to folder.id,
      WikiNodeType.PAGE to movedPage.id,
      WikiNodeType.PAGE to lastPage.id,
    )
  }

  @Test
  fun `moves a folder to the end of the top level when no folder or position is given`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val outerFolder = testWikis.createFolder(rootFolder, displayOrder = "n")
    val page = testWikis.createPage(rootFolder, displayOrder = "p")
    val folder = testWikis.createFolder(outerFolder)

    val movedFolder = wikiService.moveFolderToPosition(folder.id, null, null)

    assertThat(movedFolder.parentFolderId).isEqualTo(rootFolder.id)
    assertThat(wikiService.getChildrenOfRootFolder(rootFolder.wikiId).map { it.type to it.id }).containsExactly(
      WikiNodeType.FOLDER to outerFolder.id,
      WikiNodeType.PAGE to page.id,
      WikiNodeType.FOLDER to folder.id,
    )
  }

  @Test
  fun `refuses a position that is negative or past the end`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    assertThatThrownBy { wikiService.movePageToPosition(page.id, rootFolder.id, -1) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Position -1 is out of range; it must be from 0 to 0")
    assertThatThrownBy { wikiService.movePageToPosition(page.id, rootFolder.id, 1) }
      .isInstanceOf(InvalidInputException::class.java)
      .hasMessage("Position 1 is out of range; it must be from 0 to 0")
    assertThat(testWikis.findPage(page.id)).isEqualTo(page)
  }

  @Test
  fun `fails to move something that does not exist to a position`() {
    assertThatThrownBy { wikiService.movePageToPosition(Int.MAX_VALUE, null, null) }
      .isInstanceOf(EntityNotFoundException::class.java)
      .hasMessage("Page ${Int.MAX_VALUE} not found")
    assertThatThrownBy { wikiService.moveFolderToPosition(Int.MAX_VALUE, null, null) }
      .isInstanceOf(EntityNotFoundException::class.java)
      .hasMessage("Folder ${Int.MAX_VALUE} not found")
  }

  @Test
  fun `two moves that would put two folders inside each other cannot both succeed`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    repeat(5) {
      val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
      val firstFolder = testWikis.createFolder(rootFolder, displayOrder = "a")
      val secondFolder = testWikis.createFolder(rootFolder, displayOrder = "b")

      val outcomes = runAtTheSameTime(
        admin,
        { wikiService.moveFolder(rootFolder.wikiId, firstFolder.id, secondFolder.id, null, null) },
        { wikiService.moveFolder(rootFolder.wikiId, secondFolder.id, firstFolder.id, null, null) },
      )

      val parentIds = setOf(
        testWikis.findFolder(firstFolder.id)?.parentFolderId,
        testWikis.findFolder(secondFolder.id)?.parentFolderId,
      )
      assertThat(outcomes.count { it.isSuccess }).isEqualTo(1)
      assertThat(parentIds).contains(rootFolder.id)
    }
  }

  @Test
  fun `two moves that would together nest folders too deep cannot both succeed`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    repeat(10) {
      val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
      val outerFolder = testWikis.createFolder(rootFolder, displayOrder = "a")
      val middleFolder = testWikis.createFolder(rootFolder, displayOrder = "b")
      val innerFolder = testWikis.createFolder(rootFolder, displayOrder = "c")

      val outcomes = runAtTheSameTime(
        admin,
        { wikiService.moveFolder(rootFolder.wikiId, innerFolder.id, middleFolder.id, null, null) },
        { wikiService.moveFolder(rootFolder.wikiId, middleFolder.id, outerFolder.id, null, null) },
      )

      val innerIsInMiddle = testWikis.findFolder(innerFolder.id)?.parentFolderId == middleFolder.id
      val middleIsInOuter = testWikis.findFolder(middleFolder.id)?.parentFolderId == outerFolder.id
      assertThat(outcomes.count { it.isSuccess }).isEqualTo(1)
      assertThat(innerIsInMiddle && middleIsInOuter).isFalse()
    }
  }

  @Test
  fun `an anonymous viewer cannot change a wiki`() {
    val wiki = testWikis.createWiki()
    val rootFolder = testWikis.createRootFolder(wiki)
    val folder = testWikis.createFolder(rootFolder)
    val page = testWikis.createPage(rootFolder, displayOrder = "b")
    SecurityContextHolder.clearContext()

    writesTo(wiki, folder, page).forEach { write ->
      assertThatThrownBy { write() }.isInstanceOf(UserNotLoggedInException::class.java)
    }
    assertThat(testWikis.findFolder(folder.id)).isEqualTo(folder)
    assertThat(testWikis.findPage(page.id)).isEqualTo(page)
  }

  @Test
  fun `a user who is not an admin cannot change a wiki`() {
    val wiki = testWikis.createWiki()
    val rootFolder = testWikis.createRootFolder(wiki)
    val folder = testWikis.createFolder(rootFolder)
    val page = testWikis.createPage(rootFolder, displayOrder = "b")
    testUsers.logInAs(testUsers.createUser(role = null))

    writesTo(wiki, folder, page).forEach { write ->
      assertThatThrownBy { write() }
        .isInstanceOf(PermissionDeniedException::class.java)
        .hasMessage("Admin access required")
    }
    assertThat(testWikis.findFolder(folder.id)).isEqualTo(folder)
    assertThat(testWikis.findPage(page.id)).isEqualTo(page)
  }

  private fun runAtTheSameTime(admin: User, vararg moves: () -> Unit): List<Result<Unit>> {
    val startSignal = CountDownLatch(1)
    val executor = Executors.newFixedThreadPool(moves.size)
    try {
      val pendingOutcomes = moves.map { move ->
        executor.submit(
          Callable {
            testUsers.logInAs(admin)
            startSignal.await()
            runCatching { move() }
          }
        )
      }
      startSignal.countDown()
      return pendingOutcomes.map { it.get() }
    } finally {
      executor.shutdown()
    }
  }

  private fun writesTo(wiki: Wiki, folder: WikiFolder, page: WikiPage): List<() -> Unit> {
    return listOf(
      { wikiService.createWiki(testWikis.generateWikiName()) },
      { wikiService.createWikiFolder(wiki.id, "folder", folder.id) },
      { wikiService.createWikiPage(wiki.id, "page", folder.id) },
      { wikiService.updateWikiPage(page.id, "name", "content") },
      { wikiService.updateWikiPageName(page.id, "name") },
      { wikiService.updateWikiFolderName(folder.id, "name") },
      { wikiService.movePage(wiki.id, page.id, folder.id, null, null) },
      { wikiService.moveFolder(wiki.id, folder.id, folder.parentFolderId!!, null, null) },
      { wikiService.movePageToPosition(page.id, folder.id, null) },
      { wikiService.moveFolderToPosition(folder.id, null, null) },
      { wikiService.deletePage(page.id) },
      { wikiService.deleteFolder(folder.id) },
    )
  }

  private fun createWikiWithRootFolder(): Pair<Wiki, WikiFolder> {
    val wiki = wikiService.createWiki("wiki-${UUID.randomUUID()}")
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id) ?: error("Wiki ${wiki.id} has no root folder")
    return wiki to rootFolder
  }
}
