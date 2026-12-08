package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID

class WikiServiceIntegrationTest @Autowired constructor(
  private val wikiService: WikiService,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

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

  private fun createWikiWithRootFolder(): Pair<Wiki, WikiFolder> {
    val wiki = wikiService.createWiki("wiki-${UUID.randomUUID()}")
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id) ?: error("Wiki ${wiki.id} has no root folder")
    return wiki to rootFolder
  }
}
