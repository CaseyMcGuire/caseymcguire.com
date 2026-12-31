package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.parameter
import com.sparouting.contract.route

object LibrarySpaApplication : SinglePageApplicationDefinition {
  override val id = "library"
  override val name = "Library"
  override val urlPrefix = "library"
  override val appRootPath = "./src/main/web-frontend/apps/Library/LibraryRoot"
  override val routes = listOf(
    route("", "LibraryIndex"),
    route("assets/{assetId}", "ViewAsset"),
    route("assets/{assetId}/edit", "EditAsset", queryString = listOf(parameter("from").optional())),
  )
}
