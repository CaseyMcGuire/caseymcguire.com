package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.util.UUID

class AiChatPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testChats = TestChats(entClient)

  private val firstMoment = Instant.parse("2026-01-01T00:00:00Z")

  @Test
  fun `an admin can create and load their own chat`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val chat = saveChatFor(admin, testUsers.viewerContextFor(admin)).getOrThrow()
    val loadedChat = entClient.aiChats
      .findById(testUsers.viewerContextFor(admin), chat.id)
      .getOrThrow()

    assertThat(chat.userId).isEqualTo(admin.id)
    assertThat(loadedChat).isEqualTo(chat)
  }

  @Test
  fun `an admin cannot load another user's chat`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.aiChats.findById(testUsers.viewerContextFor(admin), otherUsersChat.id)

    assertLoadDenied(result)
  }

  @Test
  fun `a user who is not an admin cannot create or load their own chat`() {
    val user = testUsers.createUser(role = null)
    val ownChat = testChats.createChat(user)

    val createResult = saveChatFor(user, testUsers.viewerContextFor(user))
    val loadResult = entClient.aiChats.findById(testUsers.viewerContextFor(user), ownChat.id)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertThat(testChats.fetchChatsOf(user)).containsExactly(ownChat)
  }

  @Test
  fun `an anonymous viewer cannot create, load or update a chat`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(owner, updatedAt = firstMoment)

    val createResult = saveChatFor(owner, testUsers.anonymousViewerContext)
    val loadResult = entClient.aiChats.findById(testUsers.anonymousViewerContext, chat.id)
    val updateResult = entClient.aiChats
      .update(chat.id) {
        updatedAt = firstMoment.plusSeconds(1)
      }
      .save(testUsers.anonymousViewerContext)

    assertWriteDenied(createResult)
    assertLoadDenied(loadResult)
    assertWriteDenied(updateResult)
    assertThat(testChats.fetchChatsOf(owner)).containsExactly(chat)
  }

  @Test
  fun `nobody can delete a chat, not even the admin who owns it`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = entClient.aiChats.deleteById(testUsers.viewerContextFor(admin), chat.id)

    assertWriteDenied(result)
    assertThat(testChats.fetchChatsOf(admin)).containsExactly(chat)
  }

  @Test
  fun `an admin cannot create a chat for another user`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.aiChats
      .create(
        conversationId = UUID.randomUUID(),
        title = "title",
        userId = otherUser.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(testChats.fetchChatsOf(otherUser)).isEmpty()
  }

  @Test
  fun `an admin can update their own chat`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin, updatedAt = firstMoment)

    entClient.aiChats
      .update(chat.id) {
        updatedAt = firstMoment.plusSeconds(1)
      }
      .save(testUsers.viewerContextFor(admin))
      .getOrThrow()

    assertThat(testChats.findChat(chat.conversationId)?.updatedAt).isEqualTo(firstMoment.plusSeconds(1))
  }

  @Test
  fun `an admin cannot update another user's chat`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN), updatedAt = firstMoment)
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.aiChats
      .update(otherUsersChat.id) {
        updatedAt = firstMoment.plusSeconds(1)
      }
      .save(testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(testChats.findChat(otherUsersChat.conversationId)?.updatedAt).isEqualTo(firstMoment)
  }

  @Test
  fun `an admin cannot hand their chat to another user`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = entClient.aiChats
      .update(chat.id) {
        userId = otherUser.id
      }
      .save(testUsers.viewerContextFor(admin))

    assertWriteDenied(result)
    assertThat(testChats.findChat(chat.conversationId)?.userId).isEqualTo(admin.id)
  }

  @Test
  fun `a user who is not an admin cannot update their own chat`() {
    val user = testUsers.createUser(role = null)
    val chat = testChats.createChat(user, updatedAt = firstMoment)

    val result = entClient.aiChats
      .update(chat.id) {
        updatedAt = firstMoment.plusSeconds(1)
      }
      .save(testUsers.viewerContextFor(user))

    assertWriteDenied(result)
  }

  private fun saveChatFor(owner: User, viewerContext: ViewerContext<AppViewer>): MutationResult<AiChat> {
    return entClient.aiChats
      .create(
        conversationId = UUID.randomUUID(),
        title = "title",
        userId = owner.id,
      )
      .saveAndLoad(viewerContext)
  }
}
