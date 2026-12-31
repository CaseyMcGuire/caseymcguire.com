package com.caseymcguiredotcom.mcp.library.results

data class LibraryTextMatchesToolResult(
  val assetId: String,
  val assetName: String,
  val matches: List<LibraryTextMatchToolResult>,
  val totalMatches: Int,
)
