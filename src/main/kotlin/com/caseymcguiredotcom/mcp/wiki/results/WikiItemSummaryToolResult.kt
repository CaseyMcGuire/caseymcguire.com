package com.caseymcguiredotcom.mcp.wiki.results

data class WikiItemSummaryToolResult(
  val id: String,
  val type: String,
  val name: String,
  val wikiId: String,
  val parentFolderId: String?,
)
