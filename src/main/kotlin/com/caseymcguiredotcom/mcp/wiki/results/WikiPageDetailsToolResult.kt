package com.caseymcguiredotcom.mcp.wiki.results

data class WikiPageDetailsToolResult(
  val id: String,
  val name: String,
  val content: String,
  val wikiId: String,
  val parentFolderId: String,
  val updatedAt: String,
)
