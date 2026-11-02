package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.WikiApplicationAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.WikiApplicationConfig
import com.caseymcguiredotcom.generated.spa.routes.WikiRouteAccessHandlers
import com.caseymcguiredotcom.generated.spa.routes.wiki.EditWikiPageAccessHandler
import com.caseymcguiredotcom.generated.spa.routes.wiki.NewWikiPageAccessHandler
import com.caseymcguiredotcom.routes.RequireAdmin
import com.caseymcguiredotcom.views.WikiPage
import com.sparouting.contract.AccessDecision
import com.sparouting.contract.HtmlRenderer
import com.sparouting.contract.RouteRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class WikiSinglePageApplicationConfig(private val requireAdmin: RequireAdmin) {
  @Bean
  fun wikiApplicationConfig(): WikiApplicationConfig = WikiApplicationConfig(
    applicationAccessHandler = object : WikiApplicationAccessHandler() {
      override fun evaluate(request: RouteRequest): AccessDecision = AccessDecision.Allowed
    },
    routeAccessHandlers = WikiRouteAccessHandlers(
      newWikiPage = NewWikiPageAccessHandler { requireAdmin.evaluate() },
      editWikiPage = EditWikiPageAccessHandler { requireAdmin.evaluate() }
    ),
    htmlRenderer = HtmlRenderer { WikiPage(it).render() }
  )
}
