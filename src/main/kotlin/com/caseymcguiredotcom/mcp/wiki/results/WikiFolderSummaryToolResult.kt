package com.caseymcguiredotcom.mcp.wiki.results

data class WikiFolderSummaryToolResult(
  val id: Int,
  val name: String,
  val wikiId: Int,
  val parentFolderId: Int?,
)
