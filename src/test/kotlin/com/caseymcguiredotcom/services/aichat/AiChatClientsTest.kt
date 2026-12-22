package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.FakeChatModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AiChatClientsTest {

  @Test
  fun `only the models of providers that were given a chat model are available`() {
    val clients = AiChatClients(
      mapOf(
        AiChatProvider.GEMINI to FakeChatModel(),
        AiChatProvider.CLAUDE to FakeChatModel(),
      )
    )

    assertThat(clients.getAvailableModels())
      .containsExactly(
        AiChatModel.CLAUDE_FABLE_5_2,
        AiChatModel.CLAUDE_OPUS_5_6,
        AiChatModel.CLAUDE_SONNET_5_6,
        AiChatModel.CLAUDE_HAIKU_5_5,
        AiChatModel.GEMINI_4_CARBON,
        AiChatModel.GEMINI_4_NEON,
        AiChatModel.GEMINI_HELIUM,
      )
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
