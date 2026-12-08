package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.parameter
import com.sparouting.contract.route

object BlogSpaApplication : SinglePageApplicationDefinition {
  override val id = "casey_mcguire"
  override val name = "Casey McGuire"
  override val urlPrefix = ""
  override val appRootPath = "./src/main/web-frontend/apps/MainApp/MainAppRoot.tsx"
  override val routes = listOf(
    route("", "BlogIndex"),
    route("resume", "Resume"),
    route("posts", "PostsIndex"),
    route("posts/new", "NewPost", generateAccessHandler = true),
    route("posts/{id}", "ViewPost"),
    route("posts/{id}/edit", "EditPost", generateAccessHandler = true),
    route("posts/page/{id}", "ViewPostsPage"),
    route("login", "Login", queryString = listOf(parameter("returnTo").optional())),
    route("register", "Register"),
    route("tetris", "Tetris"),
    route("404", "NotFound"),
    route("500", "InternalServerError"),
    route("projects", "Projects"),
    route("nft-preview", "NftPreview")
  )
}
