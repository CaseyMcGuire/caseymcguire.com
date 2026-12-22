package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestChats
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertLoadDenied
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import entkt.runtime.result.deniedAsNull
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired

class AiChatMessagePolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
  private val testUsers: TestUsers,
  private val testChats: TestChats,
) : AbstractIntegrationTest() {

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

    val result = entClient.aiChatMessages.findById(testUsers.anonymousViewerContext, message.id)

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

    assertWriteDenied(result)
    assertThat(testChats.fetchMessages(otherUsersChat)).isEmpty()
  }

  @Test
  fun `an admin can add a user message and an assistant message to their own chat`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    saveMessageIn(chat, AiChatMessageRole.USER, testUsers.viewerContextFor(admin)).getOrThrow()
    saveMessageIn(chat, AiChatMessageRole.ASSISTANT, testUsers.viewerContextFor(admin)).getOrThrow()

    assertThat(testChats.fetchMessages(chat).map { it.role })
      .containsExactly(AiChatMessageRole.USER, AiChatMessageRole.ASSISTANT)
  }

  @Test
  fun `a user who is not an admin cannot add a message to their own chat`() {
    val user = testUsers.createUser(role = null)
    val chat = testChats.createChat(user)

    val result = saveMessageIn(chat, AiChatMessageRole.USER, testUsers.viewerContextFor(user))

    assertWriteDenied(result)
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  @Test
  fun `an anonymous viewer cannot add a message`() {
    val chat = testChats.createChat(testUsers.createUser(role = Role.ADMIN))

    val result = saveMessageIn(chat, AiChatMessageRole.USER, testUsers.anonymousViewerContext)

    assertWriteDenied(result)
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  @Test
  fun `nobody can change or delete a message, not even the admin who owns the chat`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)
    val message = testChats.createMessage(chat, AiChatMessageRole.USER, "hello")

    val changeResult = entClient.aiChatMessages
      .update(message.id) {
        content = "changed"
      }
      .save(testUsers.viewerContextFor(admin))
    val deleteResult = entClient.aiChatMessages.deleteById(testUsers.viewerContextFor(admin), message.id)

    assertWriteDenied(changeResult)
    assertWriteDenied(deleteResult)
    assertThat(testChats.fetchMessages(chat)).containsExactly(message)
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

    assertRejectedForField(result, "role")
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  @Test
  fun `accepts an assistant message naming a model and an effort that model accepts`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    saveMessageWithModel(chat, AiChatMessageRole.ASSISTANT, AiChatModel.GEMINI_HELIUM, "minimal", admin).getOrThrow()

    val message = testChats.fetchMessages(chat).single()
    assertThat(message.model).isEqualTo(AiChatModel.GEMINI_HELIUM)
    assertThat(message.effort).isEqualTo("minimal")
  }

  @Test
  fun `rejects a user message that names a model`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = saveMessageWithModel(chat, AiChatMessageRole.USER, AiChatModel.CLAUDE_SONNET_5_6, null, admin)

    assertRejectedForField(result, "model")
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  @Test
  fun `rejects an effort on a message with no model`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = saveMessageWithModel(chat, AiChatMessageRole.ASSISTANT, model = null, effort = "high", admin)

    assertRejectedForField(result, "effort")
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  @Test
  fun `rejects an effort the model does not accept`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val chat = testChats.createChat(admin)

    val result = saveMessageWithModel(chat, AiChatMessageRole.ASSISTANT, AiChatModel.GEMINI_4_CARBON, "minimal", admin)

    assertRejectedForField(result, "effort")
    assertThat(testChats.fetchMessages(chat)).isEmpty()
  }

  private fun saveMessageWithModel(
    chat: AiChat,
    role: AiChatMessageRole,
    model: AiChatModel?,
    effort: String?,
    author: User,
  ): MutationResult<Unit> {
    return entClient.aiChatMessages
      .create(
        role = role,
        content = "hello",
        chatId = chat.id,
      ) {
        this.model = model
        this.effort = effort
      }
      .save(testUsers.viewerContextFor(author))
  }

  private fun saveMessageIn(
    chat: AiChat,
    role: AiChatMessageRole,
    viewerContext: ViewerContext<AppViewer>,
  ): MutationResult<Unit> {
    return entClient.aiChatMessages
      .create(
        role = role,
        content = "hello",
        chatId = chat.id,
      )
      .save(viewerContext)
  }
}
