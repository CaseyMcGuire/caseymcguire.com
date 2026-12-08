package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.ReadResult
import entkt.runtime.result.deniedAsNull
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired

class AiChatMessagePolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)
  private val testChats = TestChats(entClient)

  @Test
  fun `an admin can load a message of their own chat`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val message = testChats.createMessage(testChats.createChat(admin), AiChatMessageRole.USER, "hello")

    val loadedMessage = entClient.aiChatMessages
      .findById(testUsers.viewerContextFor(admin), message.id)
      .getOrThrow()

    assertThat(loadedMessage).isEqualTo(message)
  }

  @Test
  fun `an admin cannot load a message of another user's chat`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    val message = testChats.createMessage(otherUsersChat, AiChatMessageRole.USER, "private")
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.aiChatMessages.findById(testUsers.viewerContextFor(admin), message.id)

    assertLoadDenied(result)
  }

  @Test
  fun `a user who is not an admin cannot load a message of their own chat`() {
    val user = testUsers.createUser(role = null)
    val message = testChats.createMessage(testChats.createChat(user), AiChatMessageRole.USER, "hello")

    val result = entClient.aiChatMessages.findById(testUsers.viewerContextFor(user), message.id)

    assertLoadDenied(result)
  }

  @Test
  fun `an anonymous viewer cannot load a message`() {
    val owner = testUsers.createUser(role = Role.ADMIN)
    val message = testChats.createMessage(testChats.createChat(owner), AiChatMessageRole.USER, "hello")

    val result = entClient.aiChatMessages.findById(ViewerContext.AsViewer<AppViewer>(AppViewer.Anonymous), message.id)

    assertLoadDenied(result)
  }

  @Test
  fun `one read over several chats allows only the messages of the viewer's chats`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val ownMessage = testChats.createMessage(testChats.createChat(admin), AiChatMessageRole.USER, "mine")
    val otherUsersMessage = testChats.createMessage(testChats.createChat(otherUser), AiChatMessageRole.USER, "theirs")
    val secondOwnMessage = testChats.createMessage(testChats.createChat(admin), AiChatMessageRole.USER, "also mine")

    val messages = entClient.aiChatMessages
      .query {
        where(AiChatMessage.id `in` listOf(ownMessage.id, otherUsersMessage.id, secondOwnMessage.id))
        orderBy(AiChatMessage.id.asc())
      }
      .all(testUsers.viewerContextFor(admin))
      .deniedAsNull()
      .getOrThrow()

    assertThat(messages).containsExactly(ownMessage, null, secondOwnMessage)
  }

  @Test
  fun `an admin cannot add a message to another user's chat`() {
    val otherUsersChat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))
    val admin = testUsers.createUser(role = Role.ADMIN)

    val result = entClient.aiChatMessages
      .create(
        role = AiChatMessageRole.USER,
        content = "hello",
        chatId = otherUsersChat.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThat(testChats.fetchMessages(otherUsersChat)).isEmpty()
  }

  @ParameterizedTest
  @EnumSource(value = AiChatMessageRole::class, names = ["SYSTEM", "TOOL"])
  fun `rejects a new message that is not from the user or the assistant`(role: AiChatMessageRole) {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = entClient.aiChatMessages
      .create(
        role = role,
        content = "hello",
        chatId = chat.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly("role")
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  private fun assertLoadDenied(result: ReadResult<AiChatMessage?>) {
    assertThat(result).isInstanceOf(ReadResult.Failed::class.java)
    assertThat((result as ReadResult.Failed).exception).isInstanceOf(EntPrivacyDeniedException::class.java)
  }
}
