package com.caseymcguiredotcom.mcp.wiki.results

data class WikiTreeToolResult(
  val wikiId: String,
  val name: String,
  val children: List<WikiTreeNodeToolResult>,
)
