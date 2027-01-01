package com.caseymcguiredotcom.mcp.library.results

data class LibraryAssetTableOfContentsToolResult(
  val assetId: String,
  val assetName: String,
  val entries: List<LibraryTableOfContentsEntryToolResult>,
)
