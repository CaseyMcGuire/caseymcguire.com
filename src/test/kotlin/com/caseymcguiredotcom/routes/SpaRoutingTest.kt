package com.caseymcguiredotcom.routes

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.generated.spa.routes.AIChatRoutes
import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireRoutes
import com.caseymcguiredotcom.generated.spa.routes.WikiRoutes
import com.caseymcguiredotcom.generated.spa.routes.WorkoutTrackerRoutes
import com.caseymcguiredotcom.graphql.query.SpaRouteResponseFetcher
import com.caseymcguiredotcom.routes.configs.AiChatConfig
import com.caseymcguiredotcom.routes.configs.BlogConfig
import com.caseymcguiredotcom.routes.configs.MovieConfig
import com.caseymcguiredotcom.routes.configs.RouteFailureConfig
import com.caseymcguiredotcom.routes.configs.WikiSinglePageApplicationConfig
import com.caseymcguiredotcom.routes.configs.WorkoutTrackerConfig
import com.caseymcguiredotcom.services.SessionService
import com.sparouting.contract.RouteTarget
import com.sparouting.contract.SinglePageApplicationConfig
import com.sparouting.spring.autoconfigure.RoutingAutoConfiguration
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.WebApplicationContextRunner
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.servlet.function.RouterFunction
import java.util.function.Supplier

class SpaRoutingTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  private val contextRunner = WebApplicationContextRunner()
    .withConfiguration(AutoConfigurations.of(RoutingAutoConfiguration::class.java))
    .withBean(EntClient::class.java, Supplier { entClient })
    .withUserConfiguration(
      BlogConfig::class.java,
      WikiSinglePageApplicationConfig::class.java,
      AiChatConfig::class.java,
      WorkoutTrackerConfig::class.java,
      MovieConfig::class.java,
      RouteFailureConfig::class.java,
      RequireAdmin::class.java,
      SessionService::class.java,
      SpaRouteResponseFetcher::class.java
    )

  private val protectedRoutes = mapOf(
    "/posts/new" to CaseyMcGuireRoutes.NewPost(),
    "/posts/1/edit" to CaseyMcGuireRoutes.EditPost("1"),
    "/wiki/new" to WikiRoutes.NewWikiPage(),
    "/wiki/example/page/edit" to WikiRoutes.EditWikiPage("example", "page"),
    "/ai_chat" to AIChatRoutes.AiChatIndex(),
    "/ai_chat/chat/b6756625-15bd-4f5e-9972-e550173fdb33" to
      AIChatRoutes.ViewChat("b6756625-15bd-4f5e-9972-e550173fdb33"),
    "/workout_tracker" to WorkoutTrackerRoutes.WorkoutIndex(),
    "/workout_tracker/workout/123" to WorkoutTrackerRoutes.ViewWorkout("123"),
    "/workout_tracker/workout/123/update" to WorkoutTrackerRoutes.UpdateWorkout("123")
  )

  @AfterEach
  fun clearSession() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `public applications render their bundles and React import maps`() = withRoutes { mvc ->
    val pages = mapOf(
      "/" to "casey_mcguire",
      "/wiki" to "wiki",
      "/movie_app/movies" to "movies"
    )
    pages.forEach { (path, bundle) ->
      val response = mvc.get(path).andExpect { status { isOk() } }.andReturn().response
      assertThat(response.contentAsString)
        .contains("/bundles/$bundle.bundle.js", "type=\"importmap\"", "react@19.2.3")
    }
  }

  @Test
  fun `anonymous users are sent to login on both page loads and navigation checks`() = withRoutes { mvc ->
    protectedRoutes.forEach { (path, target) ->
      mvc.get(path).andExpect {
        status { isFound() }
        header { string("Location", "/login") }
      }
      expectDecision(mvc, target, "denied", "/login")
    }
  }

  @Test
  fun `non-admin users are sent to not found on both page loads and navigation checks`() {
    signIn(role = null)
    withRoutes { mvc ->
      protectedRoutes.forEach { (path, target) ->
        mvc.get(path).andExpect {
          status { isFound() }
          header { string("Location", "/404") }
        }
        expectDecision(mvc, target, "denied", "/404")
      }
    }
  }

  @Test
  fun `admins can load and navigate to every protected route`() {
    signIn(Role.ADMIN)
    withRoutes { mvc ->
      protectedRoutes.forEach { (path, target) ->
        mvc.get(path).andExpect { status { isOk() } }
        expectDecision(mvc, target, "allowed")
      }
    }
  }

  @Test
  fun `a user promoted to admin after signing in can load every protected route`() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN), sessionRole = null)
    withRoutes { mvc ->
      protectedRoutes.forEach { (path, target) ->
        mvc.get(path).andExpect { status { isOk() } }
        expectDecision(mvc, target, "allowed")
      }
    }
  }

  @Test
  fun `a user demoted after signing in is sent to not found`() {
    testUsers.logInAs(testUsers.createUser(role = null), sessionRole = Role.ADMIN)
    withRoutes { mvc ->
      protectedRoutes.forEach { (path, target) ->
        mvc.get(path).andExpect {
          status { isFound() }
          header { string("Location", "/404") }
        }
        expectDecision(mvc, target, "denied", "/404")
      }
    }
  }

  @Test
  fun `ID format parsing belongs to consumers while route permissions still apply`() = withRoutes { mvc ->
    expectDecision(mvc, CaseyMcGuireRoutes.ViewPost("not-an-integer"), "allowed")
    expectDecision(mvc, CaseyMcGuireRoutes.ViewPostsPage("1abc"), "allowed")
    mvc.get("/posts/not-an-integer").andExpect { status { isOk() } }

    val chat = AIChatRoutes.ViewChat("not-a-uuid")
    val workout = WorkoutTrackerRoutes.UpdateWorkout("not-an-integer")
    expectDecision(mvc, chat, "denied", "/login")
    expectDecision(mvc, workout, "denied", "/login")

    signIn(Role.ADMIN)
    expectDecision(mvc, chat, "allowed")
    expectDecision(mvc, workout, "allowed")
    mvc.get("/ai_chat/chat/not-a-uuid").andExpect { status { isOk() } }
    mvc.get("/workout_tracker/workout/not-an-integer/update").andExpect {
      status { isOk() }
    }
  }

  @Test
  fun `missing parameters and unknown routes return semantic failures with destinations`() = withRoutes { mvc ->
    val missingId = CaseyMcGuireRoutes.ViewPost("1").copy(parameters = emptyMap())
    expectDecision(mvc, missingId, "invalid_request", "/404")
    expectDecision(mvc, RouteTarget("missing", "Missing"), "unknown_route", "/404")
  }

  @Test
  fun `workout static paths are not captured as workout IDs`() {
    signIn(Role.ADMIN)
    withRoutes { mvc ->
      listOf("create", "history").forEach { path ->
        mvc.get("/workout_tracker/workout/$path").andExpect { status { isOk() } }
      }
      expectDecision(mvc, WorkoutTrackerRoutes.WorkoutHistory(), "allowed")
    }
  }

  private fun withRoutes(assertions: (MockMvc) -> Unit) {
    contextRunner.run { context ->
      assertThat(context).hasNotFailed()
      assertThat(context.getBeansOfType(SinglePageApplicationConfig::class.java)).hasSize(5)
      val mvc = MockMvcBuilders.routerFunctions(
        *context.getBeansOfType(RouterFunction::class.java).values.toTypedArray()
      ).build()
      assertions(mvc)
    }
  }

  private fun expectDecision(mvc: MockMvc, target: RouteTarget, type: String, destination: String? = null) {
    mvc.get("/__spa/route-decision") {
      param("applicationId", target.applicationId)
      param("routeId", target.routeId)
      target.parameters.forEach { (name, value) -> param("parameters.$name", value) }
    }.andExpect {
      status { isOk() }
      header { string("Cache-Control", "no-store") }
      jsonPath("$.type") { value(type) }
      if (destination == null) {
        jsonPath("$.destination") { doesNotExist() }
      } else {
        jsonPath("$.destination") { value(destination) }
      }
      jsonPath("$.statusCode") { doesNotExist() }
    }
  }

  private fun signIn(role: Role?) {
    testUsers.logInAs(testUsers.createUser(role))
  }
}
