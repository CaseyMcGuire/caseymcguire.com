package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireRouteAccessHandlers
import com.caseymcguiredotcom.generated.spa.routes.casey_mcguire.EditPostAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.casey_mcguire.NewPostAccessHandler
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.BlogPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BlogConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun blogApplicationConfig(): CaseyMcGuireApplicationConfig = CaseyMcGuireApplicationConfig(
    applicationAccessHandler = object : CaseyMcGuireApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = AccessDecision.Allowed
    },
    routeAccessHandlers = CaseyMcGuireRouteAccessHandlers(
      newPost = NewPostAccessHandler { requireAdmin.evaluate() },
      editPost = EditPostAccessHandler { requireAdmin.evaluate() }
    ),
    htmlRenderer = HtmlRenderer { BlogPage().render() }
  )
}
