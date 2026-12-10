package com.caseymcguiredotcom.mcp.wiki.results

data class WikiTreeToolResult(
  val wikiId: Int,
  val name: String,
  val children: List<WikiTreeNodeToolResult>,
)
