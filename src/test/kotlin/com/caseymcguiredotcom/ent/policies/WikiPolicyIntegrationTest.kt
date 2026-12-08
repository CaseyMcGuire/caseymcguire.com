package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class WikiPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testWikis = TestWikis(entClient)

  @Test
  fun `an admin can create a wiki`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val name = testWikis.generateWikiName()

    entClient.wikis
      .create(name = name)
      .save(testUsers.viewerContextFor(admin))
      .getOrThrow()

    assertThat(testWikis.fetchWikisNamed(name)).hasSize(1)
  }

  @Test
  fun `a user who is not an admin cannot create a wiki`() {
    val user = testUsers.createUser(role = null)
    val name = testWikis.generateWikiName()

    val result = entClient.wikis
      .create(name = name)
      .save(testUsers.viewerContextFor(user))

    assertDenied(result)
    assertThat(testWikis.fetchWikisNamed(name)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot create a wiki`() {
    val name = testWikis.generateWikiName()

    val result = entClient.wikis
      .create(name = name)
      .save(ViewerContext.AsViewer<AppViewer>(AppViewer.Anonymous))

    assertDenied(result)
    assertThat(testWikis.fetchWikisNamed(name)).isEmpty()
  }

  @Test
  fun `rejects a second wiki with the same name`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val existingWiki = testWikis.createWiki()

    val result = entClient.wikis
      .create(name = existingWiki.name)
      .save(testUsers.viewerContextFor(admin))

    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly("name")
    assertThat(testWikis.fetchWikisNamed(existingWiki.name)).hasSize(1)
  }

  @Test
  fun `nobody can rename or delete a wiki, not even an admin`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val wiki = testWikis.createWiki()

    val renameResult = entClient.wikis
      .update(wiki.id) {
        name = testWikis.generateWikiName()
      }
      .save(testUsers.viewerContextFor(admin))
    val deleteResult = entClient.wikis.deleteById(testUsers.viewerContextFor(admin), wiki.id)

    assertDenied(renameResult)
    assertDenied(deleteResult)
    assertThat(testWikis.findWiki(wiki.id)).isEqualTo(wiki)
  }

  private fun assertDenied(result: MutationResult<*>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }
}
