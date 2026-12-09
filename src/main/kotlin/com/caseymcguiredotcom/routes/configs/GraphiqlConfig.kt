package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.GraphiQLApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.GraphiQLApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.GraphiQLRouteAccessHandlers
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.ReactPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import kotlinx.html.link
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class GraphiqlConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun graphiqlApplicationConfig(): GraphiQLApplicationConfig = GraphiQLApplicationConfig(
    applicationAccessHandler = object : GraphiQLApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = requireAdmin.evaluate()
    },
    routeAccessHandlers = GraphiQLRouteAccessHandlers(),
    htmlRenderer = HtmlRenderer { application ->
      ReactPage(application.bundleName, application.name)
        .customHead {
          link {
            rel = "stylesheet"
            href = "/bundles/graphiql.css"
          }
        }
        .render()
    }
  )
}
