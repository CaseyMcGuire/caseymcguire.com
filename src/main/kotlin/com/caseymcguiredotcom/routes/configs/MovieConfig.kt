package com.caseymcguiredotcom.routes.configs

import com.sparouting.contract.SpaApplicationDefinition
import com.caseymcguiredotcom.spa.applications.MovieSpaApplication
import io.github.caseymcguire.sparouting.spring.config.SinglePageApplicationConfig
import io.github.caseymcguire.sparouting.spring.rules.SpaRouteRule
import io.github.caseymcguire.sparouting.spring.rules.builtin.AllowAll
import org.springframework.stereotype.Component

@Component
class MovieConfig : SinglePageApplicationConfig {
  override val application: SpaApplicationDefinition = MovieSpaApplication
  override val rules: List<SpaRouteRule> = listOf(AllowAll())
}
