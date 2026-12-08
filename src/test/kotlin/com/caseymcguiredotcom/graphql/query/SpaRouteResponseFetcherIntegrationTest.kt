package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestSavedRequests
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteHttpResponse
import com.caseymcguiredotcom.codegen.graphql.types.SpaRouteParameterInput
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireRoutes
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.context.DgsContext
import com.sparouting.contract.RouteTarget
import com.sparouting.runtime.evaluation.SavedRequestResolver
import graphql.GraphQLContext
import graphql.schema.DataFetchingEnvironmentImpl
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext

class SpaRouteResponseFetcherIntegrationTest @Autowired constructor(
  private val spaRouteResponseFetcher: SpaRouteResponseFetcher,
  private val savedRequests: SavedRequestResolver,
  private val applicationContext: ApplicationContext,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @Test
  fun `answers 200 for a page anyone may open`() {
    val response = fetchResponse(CaseyMcGuireRoutes.ViewPost("1"))

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 200))
  }

  @Test
  fun `redirects an anonymous viewer from an admin page to login, with the page saved`() {
    val response = fetchResponse(CaseyMcGuireRoutes.NewPost())

    assertThat(response.statusCode).isEqualTo(302)
    assertThat(response.location).startsWith("/login?")
    assertThat(savedRequests.resolve(TestSavedRequests.readSavedRequest(response.location))).isEqualTo("/posts/new")
  }

  @Test
  fun `redirects a user who is not an admin from an admin page to not found`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = fetchResponse(CaseyMcGuireRoutes.NewPost())

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 302, location = "/404"))
  }

  @Test
  fun `answers 200 to an admin for an admin page`() {
    testUsers.logInAsAdmin()

    val response = fetchResponse(CaseyMcGuireRoutes.NewPost())

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 200))
  }

  @Test
  fun `answers 404 for a route that does not exist`() {
    val missingRoute = CaseyMcGuireRoutes.ViewPost("1").copy(routeId = "NoSuchRoute")

    val response = fetchResponse(missingRoute)

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 404))
  }

  @Test
  fun `answers 400 when a route's parameter is missing`() {
    val postWithoutId = CaseyMcGuireRoutes.ViewPost("1").copy(parameters = emptyMap())

    val response = fetchResponse(postWithoutId)

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 400))
  }

  @Test
  fun `answers 400 when a parameter is given twice`() {
    val post = CaseyMcGuireRoutes.ViewPost("1")

    val response = spaRouteResponseFetcher.spaRouteResponse(
      applicationId = post.applicationId,
      routeId = post.routeId,
      parameters = listOf(
        SpaRouteParameterInput(name = "id", value = "1"),
        SpaRouteParameterInput(name = "id", value = "2"),
      ),
      dfe = buildEnvironment(),
    )

    assertThat(response).isEqualTo(SpaRouteHttpResponse(statusCode = 400))
  }

  private fun fetchResponse(route: RouteTarget): SpaRouteHttpResponse {
    return spaRouteResponseFetcher.spaRouteResponse(
      applicationId = route.applicationId,
      routeId = route.routeId,
      parameters = route.parameters.map { (name, value) -> SpaRouteParameterInput(name = name, value = value) },
      dfe = buildEnvironment(),
    )
  }

  private fun buildEnvironment(): DgsDataFetchingEnvironment {
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .graphQLContext(GraphQLContext.of(DgsContext(requestData = null)))
      .build()

    return DgsDataFetchingEnvironment(environment, applicationContext)
  }
}
