package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteHttpResponse
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteParameterInput
import com.sparouting.contract.RouteRequest
import com.sparouting.contract.SinglePageApplicationConfig
import com.sparouting.runtime.evaluation.RouteFailureHandler
import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import com.sparouting.runtime.evaluation.RouteResult
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import com.netflix.graphql.dgs.context.DgsContext

@DgsComponent
class SpaRouteResponseFetcher(
  configs: List<SinglePageApplicationConfig>,
  failureHandler: RouteFailureHandler
) {
  private val evaluator = RouteRequestEvaluator(configs, failureHandler)

  @DgsQuery(field = DgsConstants.QUERY.SpaRouteResponse)
  fun spaRouteResponse(
    @InputArgument applicationId: String,
    @InputArgument routeId: String,
    @InputArgument parameters: List<SpaRouteParameterInput>?,
    dfe: DgsDataFetchingEnvironment
  ): SpaRouteHttpResponse {
    val routeParameters = parameters.orEmpty()
    val parameterNames = routeParameters.map { it.name }
    if (parameterNames.toSet().size != parameterNames.size) {
      return SpaRouteHttpResponse(statusCode = 400)
    }

    val parameterValues = routeParameters.associate { it.name to it.value }
    return evaluator.evaluate(
      RouteRequest(
        applicationId = applicationId,
        routeId = routeId,
        pathParameters = parameterValues,
        headers = dfe.requestHeaders()
      )
    )
      .toGraphqlType()
  }

  private fun DgsDataFetchingEnvironment.requestHeaders(): Map<String, List<String>> {
    return DgsContext.getRequestData(this)
      ?.headers
      ?.headerSet()
      ?.associate { (name, values) -> name to values.toList() }
      .orEmpty()
  }

  /** Retain the existing GraphQL response contract; spa-kit uses the semantic REST endpoint. */
  private fun RouteResult.toGraphqlType(): SpaRouteHttpResponse {
    return when (this) {
      RouteResult.Allowed -> SpaRouteHttpResponse(statusCode = 200)
      is RouteResult.Denied -> SpaRouteHttpResponse(statusCode = 302, location = destination)
      is RouteResult.UnknownRoute -> SpaRouteHttpResponse(statusCode = 404)
      is RouteResult.InvalidRequest -> SpaRouteHttpResponse(statusCode = 400)
    }
  }
}
