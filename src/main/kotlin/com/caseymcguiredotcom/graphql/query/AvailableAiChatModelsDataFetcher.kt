package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AiChatModel as GqlAiChatModel
import com.caseymcguiredotcom.services.aichat.AiChatClients
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AvailableAiChatModelsDataFetcher(
  private val aiChatClients: AiChatClients,
) {

  @DgsQuery(field = DgsConstants.QUERY.AvailableAiChatModels)
  fun getAvailableAiChatModels(): List<GqlAiChatModel> {
    return aiChatClients.getAvailableModels().map { toGqlAiChatModel(it) }
  }
}
