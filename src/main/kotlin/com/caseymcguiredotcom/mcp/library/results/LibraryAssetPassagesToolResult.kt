package com.caseymcguiredotcom.mcp.library.results

data class LibraryAssetPassagesToolResult(
  val assetId: String,
  val assetName: String,
  val passages: List<LibraryPassageToolResult>,
  val nextFromPosition: Int?,
)
