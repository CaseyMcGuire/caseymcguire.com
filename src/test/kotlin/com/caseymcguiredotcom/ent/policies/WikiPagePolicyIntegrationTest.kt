package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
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

    assertDenied(createResult)
    assertDenied(editResult)
    assertDenied(deleteResult)
    assertThat(testWikis.fetchPagesIn(rootFolder)).containsExactly(page)
  }

  @Test
  fun `an anonymous viewer cannot create a page`() {
    val rootFolder = testWikis.createRootFolder(testWikis.createWiki())

    val result = createPage(rootFolder, ViewerContext.AsViewer(AppViewer.Anonymous))

    assertDenied(result)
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

    assertRejectedForItsFolder(result)
    assertThat(testWikis.fetchPagesIn(otherWikisFolder)).isEmpty()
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

    assertRejectedForItsFolder(result)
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

  private fun assertDenied(result: MutationResult<*>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }

  private fun assertRejectedForItsFolder(result: MutationResult<*>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly("parentFolderId")
  }
}
