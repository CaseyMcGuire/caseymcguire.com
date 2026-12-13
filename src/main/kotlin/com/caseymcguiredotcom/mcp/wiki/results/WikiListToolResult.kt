package com.caseymcguiredotcom.mcp.wiki.results

data class WikiListToolResult(
  val wikis: List<WikiSummaryToolResult>,
  val nextAfterId: String?,
)
