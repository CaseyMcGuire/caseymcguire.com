package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.sparoutecontract.SpaApplicationDefinition
import com.caseymcguiredotcom.sparoutecontract.applications.MovieSpaApplication
import io.github.caseymcguire.sparouting.spring.config.SinglePageApplicationConfig
import io.github.caseymcguire.sparouting.spring.rules.SpaRouteRule
import io.github.caseymcguire.sparouting.spring.rules.builtin.AllowAll
import org.springframework.stereotype.Component

@Component
class MovieConfig : SinglePageApplicationConfig {
  override val application: SpaApplicationDefinition = MovieSpaApplication
  override val rules: List<SpaRouteRule> = listOf(AllowAll())
}
