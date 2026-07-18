package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SpaApplicationDefinition
import com.sparouting.contract.int
import com.sparouting.contract.route

object BlogSpaApplication : SpaApplicationDefinition {
  override val id = "casey_mcguire"
  override val name = "Casey McGuire"
  override val urlPrefix = ""
  override val appRootPath = "./src/main/web-frontend/apps/MainApp/MainAppRoot.tsx"
  override val routes = listOf(
    route("", "BlogIndex"),
    route("resume", "Resume"),
    route("posts", "PostsIndex"),
    route("posts/new", "NewPost"),
    route("posts/{id}", "ViewPost", parameters = listOf(int("id"))),
    route("posts/{id}/edit", "EditPost", parameters = listOf(int("id"))),
    route("posts/page/{id}", "ViewPostsPage", parameters = listOf(int("id"))),
    route("login", "Login"),
    route("register", "Register"),
    route("tetris", "Tetris"),
    route("404", "NotFound"),
    route("500", "InternalServerError"),
    route("projects", "Projects"),
    route("nft-preview", "NftPreview")
  )
}
