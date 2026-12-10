package com.caseymcguiredotcom.mcp

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestMcpClient
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import jakarta.servlet.Filter
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.web.context.WebApplicationContext

class McpTokenCheckIntegrationTest @Autowired constructor(
  webApplicationContext: WebApplicationContext,
  @Qualifier("springSecurityFilterChain") springSecurityFilterChain: Filter,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  private val mcp = TestMcpClient(webApplicationContext, springSecurityFilterChain)
  private val testUsers = TestUsers(entClient)

  @Test
  fun `a request with the configured token is served`() {
    val response = mcp.post("tools/list", emptyMap(), "Bearer ${TestMcpClient.TOKEN}")

    assertThat(response.status).isEqualTo(200)
    assertThat(response.contentAsString).contains("list_wikis", "get_wiki_tree", "get_page")
  }

  @Test
  fun `a request without a token is refused`() {
    val response = mcp.post("tools/list", emptyMap(), authorization = null)

    assertThat(response.status).isEqualTo(401)
    assertThat(response.contentAsString).isEmpty()
  }

  @Test
  fun `a request with the wrong token is refused`() {
    val response = mcp.post("tools/list", emptyMap(), "Bearer not-the-token")

    assertThat(response.status).isEqualTo(401)
  }

  @Test
  fun `a signed-in admin without the token is refused`() {
    testUsers.logInAsAdmin()

    val response = mcp.post("tools/list", emptyMap(), authorization = null)

    assertThat(response.status).isEqualTo(401)
  }

  @Test
  fun `a tool call without a token is refused`() {
    val response = mcp.post("tools/call", mapOf("name" to "list_wikis", "arguments" to emptyMap<String, Any?>()), authorization = null)

    assertThat(response.status).isEqualTo(401)
  }
}
