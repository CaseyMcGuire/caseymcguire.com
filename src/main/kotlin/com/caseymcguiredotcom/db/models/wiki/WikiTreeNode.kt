package com.caseymcguiredotcom.db.models.wiki

import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage

sealed interface WikiTreeNode

data class WikiTreeFolder(
  val folder: WikiFolder,
  val children: List<WikiTreeNode>,
) : WikiTreeNode

data class WikiTreePage(
  val page: WikiPage,
) : WikiTreeNode
