package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.WorkoutTrackerApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.WorkoutTrackerApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.WorkoutTrackerRouteAccessHandlers
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.ReactPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import kotlinx.html.style
import kotlinx.html.unsafe
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class WorkoutTrackerConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun workoutTrackerApplicationConfig(): WorkoutTrackerApplicationConfig = WorkoutTrackerApplicationConfig(
    applicationAccessHandler = object : WorkoutTrackerApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = requireAdmin.evaluate()
    },
    routeAccessHandlers = WorkoutTrackerRouteAccessHandlers(),
    htmlRenderer = HtmlRenderer { application ->
      ReactPage(application.bundleName, application.name)
        .customHead {
          style {
            unsafe {
              raw(
                """
                  body {
                    font-family: ui-sans-serif, system-ui, sans-serif,
                                 Apple Color Emoji, Segoe UI Emoji,
                                 Segoe UI Symbol, Noto Color Emoji;

                  }
                  a, a:hover, a:visited, a:active {
                    color: #2f2f2f;
                  }
                """.trimIndent()
              )
            }
          }
        }
        .render()
    }
  )
}
