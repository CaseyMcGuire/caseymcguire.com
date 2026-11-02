package com.caseymcguiredotcom.routes.configs

import com.caseymcguiredotcom.generated.spa.routes.CaseyMcGuireRoutes
import com.sparouting.runtime.evaluation.DefaultRouteFailureHandler
import com.sparouting.runtime.evaluation.RouteFailureHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RouteFailureConfig {
  @Bean
  fun routeFailureHandler(): RouteFailureHandler = DefaultRouteFailureHandler(
    unknownRouteDestination = CaseyMcGuireRoutes.NotFound(),
    invalidRequestDestination = CaseyMcGuireRoutes.NotFound()
  )
}
