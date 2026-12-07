package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.db.models.wiki.Wiki
import com.caseymcguiredotcom.db.models.wiki.WikiFolder
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import generated.jooq.tables.pojos.UsersTableRow
import com.caseymcguiredotcom.ent.schema.Role
import models.User
import models.UserDetailsImpl
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID

class WikiServiceIntegrationTest @Autowired constructor(
  private val wikiService: WikiService,
) : AbstractIntegrationTest() {

  @BeforeEach
  fun logInAsAdmin() {
    val admin = UserDetailsImpl(
      User(UsersTableRow(id = 1, role = Role.ADMIN.name, password = "hashed-password", email = "admin@example.com"))
    )
    SecurityContextHolder.getContext().authentication =
      UsernamePasswordAuthenticationToken(admin, null, admin.authorities)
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

  private fun createWikiWithRootFolder(): Pair<Wiki, WikiFolder> {
    val wiki = wikiService.createWiki("wiki-${UUID.randomUUID()}")
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id) ?: error("Wiki ${wiki.id} has no root folder")
    return wiki to rootFolder
  }
}
