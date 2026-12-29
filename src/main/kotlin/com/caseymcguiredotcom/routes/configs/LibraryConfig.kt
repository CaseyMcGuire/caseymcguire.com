package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.LibraryApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.LibraryApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.LibraryRouteAccessHandlers
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.LibraryPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LibraryConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun libraryApplicationConfig(): LibraryApplicationConfig = LibraryApplicationConfig(
    applicationAccessHandler = object : LibraryApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = requireAdmin.evaluate()
    },
    routeAccessHandlers = LibraryRouteAccessHandlers(),
    htmlRenderer = HtmlRenderer { LibraryPage().render() }
  )
}
