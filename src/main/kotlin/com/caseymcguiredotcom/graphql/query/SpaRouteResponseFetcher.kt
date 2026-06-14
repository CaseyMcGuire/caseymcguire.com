package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteHttpResponse
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteParameterInput
import io.github.caseymcguire.sparouting.spring.response.SpaRouteHttpResponse as RouteHttpResponse
import io.github.caseymcguire.sparouting.spring.response.SpaRouteResponseRequest
import io.github.caseymcguire.sparouting.spring.response.SpaRouteResponseService
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import com.netflix.graphql.dgs.context.DgsContext

@DgsComponent
class SpaRouteResponseFetcher(
  private val routeResponseService: SpaRouteResponseService
) {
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
      return RouteHttpResponse.badRequest().toGraphqlType()
    }

    val parameterValues = routeParameters.associate { it.name to it.value }
    return routeResponseService.evaluate(
      SpaRouteResponseRequest(
        applicationId = applicationId,
        routeId = routeId,
        parameters = parameterValues,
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

  private fun RouteHttpResponse.toGraphqlType(): SpaRouteHttpResponse {
    return SpaRouteHttpResponse(
      statusCode = statusCode,
      location = location
    )
  }
}
