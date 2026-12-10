package com.caseymcguiredotcom

import com.sparouting.runtime.evaluation.RouteRequestEvaluator
import org.springframework.stereotype.Component
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import org.springframework.web.util.UriComponentsBuilder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Component
class TestSavedRequests(
  routerFunctions: List<RouterFunction<ServerResponse>>,
) {
  companion object {
    fun readSavedRequest(loginUrl: String?): String? {
      val encodedSavedRequest = UriComponentsBuilder.fromUriString(checkNotNull(loginUrl))
        .build()
        .queryParams
        .getFirst(RouteRequestEvaluator.SAVED_REQUEST_PARAMETER)
        ?: return null

      return URLDecoder.decode(encodedSavedRequest, StandardCharsets.UTF_8)
    }
  }

  private val mvc = MockMvcBuilders.routerFunctions(*routerFunctions.toTypedArray()).build()

  fun fetchSavedRequestFor(adminPagePath: String): String {
    val loginUrl = mvc.get(adminPagePath)
      .andReturn()
      .response
      .getHeader("Location")

    return checkNotNull(readSavedRequest(loginUrl)) { "$adminPagePath did not redirect with a saved request" }
  }
}
