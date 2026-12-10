package com.caseymcguiredotcom.mcp

data class WikiSummary(
  val id: Int,
  val name: String,
)

data class WikiList(
  val wikis: List<WikiSummary>,
  val nextAfterId: Int?,
)

data class WikiTreeResult(
  val wikiId: Int,
  val name: String,
  val children: List<WikiTreeNodeResult>,
)

data class WikiTreeNodeResult(
  val id: Int,
  val type: String,
  val name: String,
  val children: List<WikiTreeNodeResult>?,
)

data class WikiPageDetails(
  val id: Int,
  val name: String,
  val content: String,
  val wikiId: Int,
  val parentFolderId: Int,
  val updatedAt: String,
)
