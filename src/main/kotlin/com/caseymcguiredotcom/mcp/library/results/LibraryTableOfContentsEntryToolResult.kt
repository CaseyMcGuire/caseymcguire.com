package com.caseymcguiredotcom.mcp.library.results

data class LibraryTableOfContentsEntryToolResult(
  val title: String,
  val pageNumber: Int?,
  val children: List<LibraryTableOfContentsEntryToolResult>,
)
