package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.FakeChatModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AiChatClientsTest {

  @Test
  fun `only the providers that were given a chat model are available`() {
    val clients = AiChatClients(
      mapOf(
        AiChatProvider.GEMINI to FakeChatModel(),
        AiChatProvider.CLAUDE to FakeChatModel(),
      )
    )

    assertThat(clients.getAvailableProviders()).containsExactly(AiChatProvider.CLAUDE, AiChatProvider.GEMINI)
  }

  @Test
  fun `a provider's client talks to that provider's chat model`() {
    val claudeModel = FakeChatModel(listOf("from Claude"))
    val geminiModel = FakeChatModel(listOf("from Gemini"))
    val clients = AiChatClients(
      mapOf(
        AiChatProvider.CLAUDE to claudeModel,
        AiChatProvider.GEMINI to geminiModel,
      )
    )

    val reply = clients.findClient(AiChatProvider.GEMINI)!!.prompt().user("Hi").call().content()

    assertThat(reply).isEqualTo("from Gemini")
    assertThat(claudeModel.prompts).isEmpty()
  }

  @Test
  fun `a provider without a chat model has no client`() {
    val clients = AiChatClients(mapOf(AiChatProvider.CLAUDE to FakeChatModel()))

    assertThat(clients.findClient(AiChatProvider.CHATGPT)).isNull()
  }
}
