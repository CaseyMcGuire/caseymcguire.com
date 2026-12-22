package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModel as GqlAiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.services.aichat.AiChatClients
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AvailableAiChatModelsDataFetcherTest {

  @Test
  fun `lists the models of every provider that is set up`() {
    val fetcher = AvailableAiChatModelsDataFetcher(
      AiChatClients(
        mapOf(
          AiChatProvider.CLAUDE to FakeChatModel(),
          AiChatProvider.CHATGPT to FakeChatModel(),
          AiChatProvider.GEMINI to FakeChatModel(),
        )
      )
    )

    val models = fetcher.getAvailableAiChatModels()

    assertThat(models).containsExactly(
      GqlAiChatModel.CLAUDE_FABLE_5_2,
      GqlAiChatModel.CLAUDE_OPUS_5_6,
      GqlAiChatModel.CLAUDE_SONNET_5_6,
      GqlAiChatModel.CLAUDE_HAIKU_5_5,
      GqlAiChatModel.GPT_6_2_SOL,
      GqlAiChatModel.GPT_6_3_ASTRA,
      GqlAiChatModel.GEMINI_4_CARBON,
      GqlAiChatModel.GEMINI_4_NEON,
      GqlAiChatModel.GEMINI_HELIUM,
    )
  }

  @Test
  fun `leaves out the models of a provider that is not set up`() {
    val fetcher = AvailableAiChatModelsDataFetcher(
      AiChatClients(mapOf(AiChatProvider.CLAUDE to FakeChatModel()))
    )

    val models = fetcher.getAvailableAiChatModels()

    assertThat(models).containsExactly(
      GqlAiChatModel.CLAUDE_FABLE_5_2,
      GqlAiChatModel.CLAUDE_OPUS_5_6,
      GqlAiChatModel.CLAUDE_SONNET_5_6,
      GqlAiChatModel.CLAUDE_HAIKU_5_5,
    )
  }
}
