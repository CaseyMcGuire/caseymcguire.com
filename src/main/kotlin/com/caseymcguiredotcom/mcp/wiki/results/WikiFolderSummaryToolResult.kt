package com.caseymcguiredotcom.mcp.wiki.results

data class WikiFolderSummaryToolResult(
  val id: String,
  val name: String,
  val wikiId: String,
  val parentFolderId: String?,
)
