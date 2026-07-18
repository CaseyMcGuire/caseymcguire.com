package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SpaApplicationDefinition
import com.sparouting.contract.route

object MovieSpaApplication : SpaApplicationDefinition {
  override val id = "movies"
  override val name = "Movies"
  override val urlPrefix = "movie_app"
  override val appRootPath = "./src/main/web-frontend/apps/MovieApp/MovieAppRoot"
  override val routes = listOf(
    route("movies", "MoviesIndex"),
    route("tv", "TelevisionIndex")
  )
}
