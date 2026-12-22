package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModel as GqlAiChatModel
import com.caseymcguiredotcom.ent.schema.AiChatModel
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AvailableAiChatModelsDataFetcher(
  private val aiChatClients: AiChatClients,
) {

  @DgsQuery(field = DgsConstants.QUERY.AvailableAiChatModels)
  fun getAvailableAiChatModels(): List<GqlAiChatModel> {
    return aiChatClients.getAvailableModels().map { toGqlModel(it) }
  }

  private fun toGqlModel(model: AiChatModel): GqlAiChatModel {
    return when (model) {
      AiChatModel.CLAUDE_FABLE_5_2 -> GqlAiChatModel.CLAUDE_FABLE_5_2
      AiChatModel.CLAUDE_OPUS_5_6 -> GqlAiChatModel.CLAUDE_OPUS_5_6
      AiChatModel.CLAUDE_SONNET_5_6 -> GqlAiChatModel.CLAUDE_SONNET_5_6
      AiChatModel.CLAUDE_HAIKU_5_5 -> GqlAiChatModel.CLAUDE_HAIKU_5_5
      AiChatModel.GPT_6_2_SOL -> GqlAiChatModel.GPT_6_2_SOL
      AiChatModel.GPT_6_3_ASTRA -> GqlAiChatModel.GPT_6_3_ASTRA
      AiChatModel.GEMINI_4_CARBON -> GqlAiChatModel.GEMINI_4_CARBON
      AiChatModel.GEMINI_4_NEON -> GqlAiChatModel.GEMINI_4_NEON
      AiChatModel.GEMINI_HELIUM -> GqlAiChatModel.GEMINI_HELIUM
    }
  }
}
