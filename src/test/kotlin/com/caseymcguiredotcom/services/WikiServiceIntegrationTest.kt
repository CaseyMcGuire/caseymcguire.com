package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.result.EntTargetAbsentException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class WikiServiceIntegrationTest @Autowired constructor(
  private val wikiService: WikiService,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWikis = TestWikis(entClient)

  @BeforeEach
  fun logInAsAdmin() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))
  }

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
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
      .containsExactly("a", "b", "c")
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

  @Test
  fun `an admin demoted after signing in cannot change a wiki, and a promoted user can`() {
    val wiki = testWikis.createWiki()
    val rootFolder = testWikis.createRootFolder(wiki)

    testUsers.logInAs(testUsers.createUser(role = null), sessionRole = Role.ADMIN)
    assertThatThrownBy { wikiService.createWikiPage(wiki.id, "page", rootFolder.id) }
      .isInstanceOf(PermissionDeniedException::class.java)

    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN), sessionRole = null)
    assertThat(wikiService.createWikiPage(wiki.id, "page", rootFolder.id).wikiId).isEqualTo(wiki.id)
  }

  private fun writesTo(wiki: Wiki, folder: WikiFolder, page: WikiPage): List<() -> Unit> {
    return listOf(
      { wikiService.createWiki(testWikis.generateWikiName()) },
      { wikiService.createWikiFolder(wiki.id, "folder", folder.id) },
      { wikiService.createWikiPage(wiki.id, "page", folder.id) },
      { wikiService.updateWikiPage(page.id, "name", "content") },
      { wikiService.updateWikiPageName(page.id, "name") },
      { wikiService.updateWikiFolderName(folder.id, "name") },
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
