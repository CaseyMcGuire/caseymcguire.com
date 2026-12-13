package com.caseymcguiredotcom.mcp.wiki.results

data class WikiPageSummaryToolResult(
  val id: String,
  val name: String,
  val wikiId: String,
  val parentFolderId: String,
  val updatedAt: String,
)
