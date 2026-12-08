package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntPrivacyDeniedException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.ReadResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class UserPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  private val anonymousViewer = ViewerContext.AsViewer<AppViewer>(AppViewer.Anonymous)

  @Test
  fun `a signed-in viewer can load their own user`() {
    val user = testUsers.createUser(role = null)

    val loadedUser = entClient.users
      .findById(testUsers.viewerContextFor(user), user.id)
      .getOrThrow()

    assertThat(loadedUser).isEqualTo(user)
  }

  @Test
  fun `a signed-in viewer cannot load another user`() {
    val viewer = testUsers.createUser(role = null)
    val otherUser = testUsers.createUser(role = null)

    val result = entClient.users.findById(testUsers.viewerContextFor(viewer), otherUser.id)

    assertDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a user by id`() {
    val user = testUsers.createUser(role = null)

    val result = entClient.users.findById(anonymousViewer, user.id)

    assertDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a user by email`() {
    val user = testUsers.createUser(role = null)

    val result = entClient.users.indexes
      .email(user.email)
      .find(anonymousViewer)

    assertDenied(result)
  }

  @Test
  fun `an anonymous viewer can create a user with no role`() {
    val email = testUsers.generateEmail()

    val result = entClient.users
      .create(
        password = "hashed-password",
        email = email,
      )
      .save(anonymousViewer)

    result.getOrThrow()
    assertThat(testUsers.findUserByEmail(email)).isNotNull
  }

  @Test
  fun `an anonymous viewer cannot create a user with a role`() {
    val email = testUsers.generateEmail()

    val result = entClient.users
      .create(
        password = "hashed-password",
        email = email,
      ) {
        role = Role.ADMIN
      }
      .save(anonymousViewer)

    assertCreateDenied(result)
    assertThat(testUsers.findUserByEmail(email)).isNull()
  }

  @Test
  fun `an admin can create a user with a role`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val email = testUsers.generateEmail()

    val result = entClient.users
      .create(
        password = "hashed-password",
        email = email,
      ) {
        role = Role.ADMIN
      }
      .save(testUsers.viewerContextFor(admin))

    result.getOrThrow()
    assertThat(testUsers.findUserByEmail(email)?.role).isEqualTo(Role.ADMIN)
  }

  private fun assertDenied(result: ReadResult<User?>) {
    assertThat(result).isInstanceOf(ReadResult.Failed::class.java)
    assertThat((result as ReadResult.Failed).exception).isInstanceOf(EntPrivacyDeniedException::class.java)
  }

  private fun assertCreateDenied(result: MutationResult<Unit>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }
}
