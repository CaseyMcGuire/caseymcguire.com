package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AiChatConfig
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelGroup
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModelOption
import com.caseymcguiredotcom.codegen.graphql.types.AiChatProvider as GqlAiChatProvider
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2Option
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5Option
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6Option
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Effort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6Option
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonOption
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonOption
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumOption
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumThinkingLevel
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolOption
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolReasoningEffort
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraOption
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraReasoningEffort
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeFable5_2EffortOption
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeOpus5_6EffortOption
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeSonnet5_6EffortOption
import com.caseymcguiredotcom.codegen.graphql.types.ClaudeHaiku5_5EffortOption
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_2SolReasoningEffortOption
import com.caseymcguiredotcom.codegen.graphql.types.Gpt6_3AstraReasoningEffortOption
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4CarbonThinkingLevelOption
import com.caseymcguiredotcom.codegen.graphql.types.Gemini4NeonThinkingLevelOption
import com.caseymcguiredotcom.codegen.graphql.types.GeminiHeliumThinkingLevelOption
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatProvider
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AiChatConfigDataFetcher(
  private val aiChatClients: AiChatClients,
) {

  @DgsQuery(field = DgsConstants.QUERY.AiChatConfig)
  fun getAiChatConfig(): AiChatConfig {
    val availableModels = aiChatClients.getAvailableModels()
    val modelsByProvider = availableModels.groupBy { it.provider.toGraphqlType() }

    // The GraphQL provider enum lists providers in the order shown in the picker.
    val modelGroups = GqlAiChatProvider.entries.mapNotNull { provider ->
      val models = modelsByProvider[provider] ?: return@mapNotNull null
      AiChatModelGroup(
        provider = provider,
        label = provider.getDisplayName(),
        models = models.map(::toOption),
      )
    }

    val defaultModel = availableModels.find { it == AiChatModel.GPT_6_3_ASTRA }
      ?: availableModels.firstOrNull()

    return AiChatConfig(
      defaultModel = defaultModel?.let(::toGqlAiChatModel),
      modelGroups = modelGroups,
    )
  }

  private fun AiChatProvider.toGraphqlType(): GqlAiChatProvider {
    return when (this) {
      AiChatProvider.CHATGPT -> GqlAiChatProvider.CHATGPT
      AiChatProvider.CLAUDE -> GqlAiChatProvider.CLAUDE
      AiChatProvider.GEMINI -> GqlAiChatProvider.GEMINI
    }
  }

  private fun GqlAiChatProvider.getDisplayName(): String {
    return when (this) {
      GqlAiChatProvider.CHATGPT -> "OpenAI"
      GqlAiChatProvider.CLAUDE -> "Anthropic"
      GqlAiChatProvider.GEMINI -> "Google"
    }
  }

  private fun toOption(model: AiChatModel): AiChatModelOption {
    return when (model) {
      AiChatModel.CLAUDE_FABLE_5_2 -> ClaudeFable5_2Option(
        model = toGqlAiChatModel(model),
        label = model.label,
        efforts = buildEffortOptions(model, ::ClaudeFable5_2EffortOption),
        defaultEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.CLAUDE_OPUS_5_6 -> ClaudeOpus5_6Option(
        model = toGqlAiChatModel(model),
        label = model.label,
        efforts = buildEffortOptions(model, ::ClaudeOpus5_6EffortOption),
        defaultEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.CLAUDE_SONNET_5_6 -> ClaudeSonnet5_6Option(
        model = toGqlAiChatModel(model),
        label = model.label,
        efforts = buildEffortOptions(model, ::ClaudeSonnet5_6EffortOption),
        defaultEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.CLAUDE_HAIKU_5_5 -> ClaudeHaiku5_5Option(
        model = toGqlAiChatModel(model),
        label = model.label,
        efforts = buildEffortOptions(model, ::ClaudeHaiku5_5EffortOption),
        defaultEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.GPT_6_2_SOL -> Gpt6_2SolOption(
        model = toGqlAiChatModel(model),
        label = model.label,
        reasoningEfforts = buildEffortOptions(model, ::Gpt6_2SolReasoningEffortOption),
        defaultReasoningEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.GPT_6_3_ASTRA -> Gpt6_3AstraOption(
        model = toGqlAiChatModel(model),
        label = model.label,
        reasoningEfforts = buildEffortOptions(model, ::Gpt6_3AstraReasoningEffortOption),
        defaultReasoningEffort = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.GEMINI_4_CARBON -> Gemini4CarbonOption(
        model = toGqlAiChatModel(model),
        label = model.label,
        thinkingLevels = buildEffortOptions(model, ::Gemini4CarbonThinkingLevelOption),
        defaultThinkingLevel = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.GEMINI_4_NEON -> Gemini4NeonOption(
        model = toGqlAiChatModel(model),
        label = model.label,
        thinkingLevels = buildEffortOptions(model, ::Gemini4NeonThinkingLevelOption),
        defaultThinkingLevel = toGqlEffort(model.defaultEffort),
      )
      AiChatModel.GEMINI_HELIUM -> GeminiHeliumOption(
        model = toGqlAiChatModel(model),
        label = model.label,
        thinkingLevels = buildEffortOptions(model, ::GeminiHeliumThinkingLevelOption),
        defaultThinkingLevel = toGqlEffort(model.defaultEffort),
      )
    }
  }

  private inline fun <reified Effort : Enum<Effort>, EffortOption> buildEffortOptions(
    model: AiChatModel,
    buildOption: (value: Effort, label: String) -> EffortOption,
  ): List<EffortOption> {
    return model.acceptedEfforts.map { effort ->
      buildOption(toGqlEffort(effort), toEffortLabel(effort))
    }
  }

  private inline fun <reified Effort : Enum<Effort>> toGqlEffort(effort: String): Effort {
    return enumValueOf<Effort>(effort.uppercase())
  }
}
