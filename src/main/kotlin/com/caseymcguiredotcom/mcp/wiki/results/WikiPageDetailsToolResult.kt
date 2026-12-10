package com.caseymcguiredotcom.mcp.wiki.results

data class WikiPageDetailsToolResult(
  val id: Int,
  val name: String,
  val content: String,
  val wikiId: Int,
  val parentFolderId: Int,
  val updatedAt: String,
)
