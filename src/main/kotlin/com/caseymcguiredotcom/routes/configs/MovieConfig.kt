package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.MoviesApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.MoviesApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.MoviesRouteAccessHandlers
import com.caseymcguiredotcom.views.ReactPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MovieConfig {
  @Bean
  fun moviesApplicationConfig(): MoviesApplicationConfig = MoviesApplicationConfig(
    applicationAccessHandler = object : MoviesApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = AccessDecision.Allowed
    },
    routeAccessHandlers = MoviesRouteAccessHandlers(),
    htmlRenderer = HtmlRenderer { ReactPage(it.bundleName, it.name).render() }
  )
}
