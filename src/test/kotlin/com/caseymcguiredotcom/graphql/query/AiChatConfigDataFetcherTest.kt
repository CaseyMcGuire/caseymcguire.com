package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.FakeChatModel
import com.caseymcguiredotcom.codegen.graphql.types.AiChatConfig
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModel as GqlAiChatModel
import com.caseymcguiredotcom.codegen.graphql.types.AiChatProvider as GqlAiChatProvider
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonOption
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevelOption
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.services.aichat.AiChatClients
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AiChatConfigDataFetcherTest {

  @Test
  fun `groups models by provider in picker order`() {
    val config = getConfig(AiChatProvider.GEMINI, AiChatProvider.CLAUDE, AiChatProvider.CHATGPT)

    assertThat(config.modelGroups.map { it.provider }).containsExactly(
      GqlAiChatProvider.CHATGPT,
      GqlAiChatProvider.CLAUDE,
      GqlAiChatProvider.GEMINI,
    )
    assertThat(config.modelGroups.map { it.label }).containsExactly("OpenAI", "Anthropic", "Google")

    val (openAi, anthropic, google) = config.modelGroups
    assertThat(openAi.models.map { it.model }).containsExactly(
      GqlAiChatModel.GPT_6_2_SOL,
      GqlAiChatModel.GPT_6_3_ASTRA,
    )
    assertThat(anthropic.models.map { it.model }).containsExactly(
      GqlAiChatModel.CLAUDE_FABLE_5_2,
      GqlAiChatModel.CLAUDE_OPUS_5_6,
      GqlAiChatModel.CLAUDE_SONNET_5_6,
      GqlAiChatModel.CLAUDE_HAIKU_5_5,
    )
    assertThat(google.models.map { it.model }).containsExactly(
      GqlAiChatModel.GEMINI_4_CARBON,
      GqlAiChatModel.GEMINI_4_NEON,
      GqlAiChatModel.GEMINI_HELIUM,
    )
  }

  @Test
  fun `prefers Astra even when another model is listed first`() {
    val config = getConfig(AiChatProvider.CLAUDE, AiChatProvider.CHATGPT)

    assertThat(config.defaultModel).isEqualTo(GqlAiChatModel.GPT_6_3_ASTRA)
  }

  @Test
  fun `falls back to the first available model and skips unavailable providers`() {
    val config = getConfig(AiChatProvider.GEMINI)

    assertThat(config.modelGroups.map { it.provider }).containsExactly(GqlAiChatProvider.GEMINI)
    assertThat(config.defaultModel).isEqualTo(GqlAiChatModel.GEMINI_4_CARBON)
  }

  @Test
  fun `has no groups or default when no providers are configured`() {
    val config = getConfig()

    assertThat(config.modelGroups).isEmpty()
    assertThat(config.defaultModel).isNull()
  }

  @Test
  fun `an option carries its model's label, the efforts it accepts and its default effort`() {
    val config = getConfig(AiChatProvider.GEMINI)
    val carbon = config.modelGroups.single().models.first()

    assertThat(carbon).isEqualTo(
      Gemini4CarbonOption(
        model = GqlAiChatModel.GEMINI_4_CARBON,
        label = "Gemini 4 Carbon",
        thinkingLevels = listOf(
          Gemini4CarbonThinkingLevelOption(Gemini4CarbonThinkingLevel.LOW, "Low"),
          Gemini4CarbonThinkingLevelOption(Gemini4CarbonThinkingLevel.MEDIUM, "Medium"),
          Gemini4CarbonThinkingLevelOption(Gemini4CarbonThinkingLevel.HIGH, "High"),
        ),
        defaultThinkingLevel = Gemini4CarbonThinkingLevel.HIGH,
      )
    )
  }

  private fun getConfig(vararg providers: AiChatProvider): AiChatConfig {
    // Only the supplied providers have chat clients, as if only their API keys were configured.
    val clients = AiChatClients(providers.associateWith { FakeChatModel() })
    return AiChatConfigDataFetcher(clients).getAiChatConfig()
  }
}
