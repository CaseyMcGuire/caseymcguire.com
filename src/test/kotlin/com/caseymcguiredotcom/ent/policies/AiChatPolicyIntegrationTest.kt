package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.result.EntMutationPrivacyDeniedException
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

    assertDenied(result)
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

    assertDenied(result)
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

    assertDenied(result)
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

    assertDenied(result)
  }

  private fun assertDenied(result: MutationResult<Unit>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
  }
}
