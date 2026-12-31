package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class UserPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
  private val testUsers: TestUsers,
) : AbstractIntegrationTest() {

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

    assertLoadDenied(result)
  }

  @Test
  fun `an admin can load another user`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = null)

    val loadedUser = entClient.users
      .findById(testUsers.viewerContextFor(admin), otherUser.id)
      .getOrThrow()

    assertThat(loadedUser).isEqualTo(otherUser)
  }

  @Test
  fun `an anonymous viewer cannot load a user by id`() {
    val user = testUsers.createUser(role = null)

    val result = entClient.users.findById(testUsers.anonymousViewerContext, user.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a user by email`() {
    val user = testUsers.createUser(role = null)

    val result = entClient.users.indexes
      .email(user.email)
      .find(testUsers.anonymousViewerContext)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer can create a user with no role`() {
    val email = testUsers.generateEmail()

    val result = entClient.users
      .create(
        password = "hashed-password",
        email = email,
      )
      .save(testUsers.anonymousViewerContext)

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
      .save(testUsers.anonymousViewerContext)

    assertWriteDenied(result)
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

  @Test
  fun `a signed-in user who is not an admin cannot create a user`() {
    val user = testUsers.createUser(role = null)
    val email = testUsers.generateEmail()

    val result = entClient.users
      .create(
        password = "hashed-password",
        email = email,
      )
      .save(testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testUsers.findUserByEmail(email)).isNull()
  }

  @Test
  fun `a user cannot give themselves a role`() {
    val user = testUsers.createUser(role = null)

    val result = entClient.users
      .update(user.id) {
        role = Role.ADMIN
      }
      .save(testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testUsers.findUserByEmail(user.email)?.role).isNull()
  }

  @Test
  fun `nobody can change or delete a user, not even an admin`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val user = testUsers.createUser(role = null)

    val changeResult = entClient.users
      .update(user.id) {
        role = Role.ADMIN
      }
      .save(testUsers.viewerContextFor(admin))
    val deleteResult = entClient.users.deleteById(testUsers.viewerContextFor(admin), user.id)
    val deleteOwnAccountResult = entClient.users.deleteById(testUsers.viewerContextFor(user), user.id)

    assertWriteDenied(changeResult)
    assertWriteDenied(deleteResult)
    assertWriteDenied(deleteOwnAccountResult)
    assertThat(testUsers.findUserByEmail(user.email)).isEqualTo(user)
  }
}
