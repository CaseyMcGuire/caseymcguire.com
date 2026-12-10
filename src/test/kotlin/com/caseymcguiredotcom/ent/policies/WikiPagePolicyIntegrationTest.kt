package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant

class WikiPagePolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWikis = TestWikis(entClient)

  @Test
  fun `an admin can create, edit and delete a page`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())

    val page = createPage(rootFolder, adminContext).getOrThrow()
    val editedPage = entClient.wikiPages
      .update(page.id) {
        content = "edited"
      }
      .saveAndLoad(adminContext)
      .getOrThrow()
    val wasDeleted = entClient.wikiPages.deleteById(adminContext, page.id).getOrThrow()

    assertThat(editedPage.content).isEqualTo("edited")
    assertThat(wasDeleted).isTrue()
    assertThat(testWikis.findPage(page.id)).isNull()
  }

  @Test
  fun `a user who is not an admin cannot create, edit or delete a page`() {
    val userContext = testUsers.viewerContextFor(testUsers.createUser(role = null))
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    val createResult = createPage(rootFolder, userContext)
    val editResult = entClient.wikiPages
      .update(page.id) {
        content = "edited"
      }
      .save(userContext)
    val deleteResult = entClient.wikiPages.deleteById(userContext, page.id)

    assertWriteDenied(createResult)
    assertWriteDenied(editResult)
    assertWriteDenied(deleteResult)
    assertThat(testWikis.fetchPagesIn(rootFolder)).containsExactly(page)
  }

  @Test
  fun `the AI agent can create and edit a page but cannot delete one`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())

    val page = createPage(rootFolder, testUsers.aiAgentViewerContext).getOrThrow()
    val editedPage = entClient.wikiPages
      .update(page.id) {
        content = "edited"
      }
      .saveAndLoad(testUsers.aiAgentViewerContext)
      .getOrThrow()
    val deleteResult = entClient.wikiPages.deleteById(testUsers.aiAgentViewerContext, page.id)

    assertThat(editedPage.content).isEqualTo("edited")
    assertWriteDenied(deleteResult)
    assertThat(testWikis.findPage(page.id)).isNotNull()
  }

  @Test
  fun `an anonymous viewer can load a page`() {
    val page = testWikis.createPage(testWikis.createRootFolder(testWikis.createWiki()))

    val loadedPage = entClient.wikiPages
      .findById(testUsers.anonymousViewerContext, page.id)
      .getOrThrow()

    assertThat(loadedPage).isEqualTo(page)
  }

  @Test
  fun `an anonymous viewer cannot edit or delete a page`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    val editResult = entClient.wikiPages
      .update(page.id) {
        content = "edited"
      }
      .save(testUsers.anonymousViewerContext)
    val deleteResult = entClient.wikiPages.deleteById(testUsers.anonymousViewerContext, page.id)

    assertWriteDenied(editResult)
    assertWriteDenied(deleteResult)
    assertThat(testWikis.fetchPagesIn(rootFolder)).containsExactly(page)
  }

  @Test
  fun `an anonymous viewer cannot create a page`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())

    val result = createPage(rootFolder, testUsers.anonymousViewerContext)

    assertWriteDenied(result)
    assertThat(testWikis.fetchPagesIn(rootFolder)).isEmpty()
  }

  @Test
  fun `rejects a page whose folder is in another wiki`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val wiki = testWikis.createWiki()
    val otherWikisFolder = testWikis.createRootFolder(testWikis.createWiki())
    val now = Instant.now()

    val result = entClient.wikiPages
      .create(
        name = "page",
        content = "",
        displayOrder = "a",
        createdAt = now,
        updatedAt = now,
        wikiId = wiki.id,
        parentFolderId = otherWikisFolder.id,
      )
      .save(adminContext)

    assertRejectedForField(result, "parentFolderId")
    assertThat(testWikis.fetchPagesIn(otherWikisFolder)).isEmpty()
  }

  @Test
  fun `rejects a page whose folder does not exist`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val wiki = testWikis.createWiki()
    val now = Instant.now()

    val result = entClient.wikiPages
      .create(
        name = "page",
        content = "",
        displayOrder = "a",
        createdAt = now,
        updatedAt = now,
        wikiId = wiki.id,
        parentFolderId = Int.MAX_VALUE,
      )
      .save(adminContext)

    assertRejectedForField(result, "parentFolderId")
  }

  @Test
  fun `rejects an update that puts a page in another wiki's folder`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())
    val otherWikisFolder = testWikis.createRootFolder(testWikis.createWiki())
    val page = testWikis.createPage(rootFolder)

    val result = entClient.wikiPages
      .update(page.id) {
        parentFolderId = otherWikisFolder.id
      }
      .save(adminContext)

    assertRejectedForField(result, "parentFolderId")
    assertThat(testWikis.findPage(page.id)?.parentFolderId).isEqualTo(rootFolder.id)
  }

  private fun createPage(folder: WikiFolder, viewerContext: ViewerContext<AppViewer>) =
    entClient.wikiPages
      .create(
        name = "page",
        content = "",
        displayOrder = "a",
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
        wikiId = folder.wikiId,
        parentFolderId = folder.id,
      )
      .saveAndLoad(viewerContext)
}
