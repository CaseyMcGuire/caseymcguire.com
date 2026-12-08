package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.route

object GraphiqlSpaApplication : SinglePageApplicationDefinition {
  override val id = "graphiql"
  override val name = "GraphiQL"
  override val urlPrefix = "graphiql"
  override val appRootPath = "./src/main/web-frontend/apps/Graphiql/GraphiqlPage"
  override val routes = listOf(
    route("", "GraphiqlIndex")
  )
}
