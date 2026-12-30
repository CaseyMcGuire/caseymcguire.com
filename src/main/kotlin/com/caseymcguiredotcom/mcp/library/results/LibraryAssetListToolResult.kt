package com.caseymcguiredotcom.mcp.library.results

data class LibraryAssetListToolResult(
  val assets: List<LibraryAssetSummaryToolResult>,
  val nextAfterId: String?,
)
