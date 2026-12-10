package com.caseymcguiredotcom

import jakarta.servlet.Filter
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper

@Component
class TestMcpClient(
  webApplicationContext: WebApplicationContext,
  @Qualifier("springSecurityFilterChain") springSecurityFilterChain: Filter,
) {
  companion object {
    const val TOKEN = "test-mcp-token"
  }

  private val jsonMapper = JsonMapper.builder().build()

  private val mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
    .addFilters<DefaultMockMvcBuilder>(springSecurityFilterChain)
    .build()

  fun post(method: String, params: Map<String, Any?>, authorization: String?): MockHttpServletResponse {
    val body = mapOf("jsonrpc" to "2.0", "id" to 1, "method" to method, "params" to params)

    return mvc
      .post("/mcp") {
        contentType = MediaType.APPLICATION_JSON
        accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
        if (authorization != null) {
          header(HttpHeaders.AUTHORIZATION, authorization)
        }
        content = jsonMapper.writeValueAsString(body)
      }
      .andReturn()
      .response
  }

  fun callTool(name: String, arguments: Map<String, Any?> = emptyMap()): JsonNode {
    val result = fetchToolResult(name, arguments)
    check(!result.path("isError").asBoolean()) { "$name failed: ${readText(result)}" }

    return jsonMapper.readTree(readText(result))
  }

  fun callToolExpectingError(name: String, arguments: Map<String, Any?> = emptyMap()): String {
    val result = fetchToolResult(name, arguments)
    check(result.path("isError").asBoolean()) { "$name succeeded: ${readText(result)}" }

    return readText(result)
  }

  private fun fetchToolResult(name: String, arguments: Map<String, Any?>): JsonNode {
    val response = post("tools/call", mapOf("name" to name, "arguments" to arguments), "Bearer $TOKEN")
    check(response.status == 200) { "tools/call $name returned ${response.status}: ${response.contentAsString}" }

    val result = jsonMapper.readTree(response.contentAsString).path("result")
    check(!result.isMissingNode) { "tools/call $name returned no result: ${response.contentAsString}" }

    return result
  }

  private fun readText(toolResult: JsonNode): String {
    return toolResult.path("content").path(0).path("text").asString()
  }
}
