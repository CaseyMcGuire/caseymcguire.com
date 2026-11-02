package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.route

object WikiSpaApplication : SinglePageApplicationDefinition {
  override val id = "wiki"
  override val name = "Wiki"
  override val urlPrefix = "wiki"
  override val appRootPath = "./src/main/web-frontend/apps/Wiki/WikiRoot.tsx"
  override val routes = listOf(
    route("", "WikiHome"),
    route("new", "NewWikiPage", generateAccessHandler = true),
    route("{wikiId}", "WikiIndex"),
    route(
      "{wikiId}/{pageId}",
      "WikiPage"
    ),
    route(
      "{wikiId}/{pageId}/edit",
      "EditWikiPage",
      generateAccessHandler = true
    )
  )
}
