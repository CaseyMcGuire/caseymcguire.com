package com.caseymcguiredotcom.mcp.library.results

data class LibrarySearchMatchToolResult(
  val assetId: String,
  val assetName: String,
  val pageNumber: Int,
  val position: Int,
  val text: String,
  val similarity: Double,
)
