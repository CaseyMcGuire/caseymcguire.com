package com.caseymcguiredotcom.mcp.wiki.results

data class WikiTreeNodeToolResult(
  val id: String,
  val type: String,
  val name: String,
  val children: List<WikiTreeNodeToolResult>?,
)
