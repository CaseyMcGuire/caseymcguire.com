package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.AIChatApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.AIChatApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.AIChatRouteAccessHandlers
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.AiChatPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AiChatConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun aiChatApplicationConfig(): AIChatApplicationConfig = AIChatApplicationConfig(
    applicationAccessHandler = object : AIChatApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = requireAdmin.evaluate()
    },
    routeAccessHandlers = AIChatRouteAccessHandlers(),
    htmlRenderer = HtmlRenderer { AiChatPage().render() }
  )
}
