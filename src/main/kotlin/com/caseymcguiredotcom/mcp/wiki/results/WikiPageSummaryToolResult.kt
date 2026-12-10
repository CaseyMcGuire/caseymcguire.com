package com.caseymcguiredotcom.mcp.wiki.results

data class WikiPageSummaryToolResult(
  val id: Int,
  val name: String,
  val wikiId: Int,
  val parentFolderId: Int,
  val updatedAt: String,
)
