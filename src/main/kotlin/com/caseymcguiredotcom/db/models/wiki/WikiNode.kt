package com.caseymcguiredotcom.db.models.wiki

import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage

sealed interface WikiNode {
  val id: Int
  val wikiId: Int
  val displayOrder: String
  val type: WikiNodeType
}

data class WikiNodeFolder(val folder: WikiFolder) : WikiNode {
  override val id = folder.id
  override val displayOrder: String = folder.displayOrder
  override val type = WikiNodeType.FOLDER
  override val wikiId = folder.wikiId
}
data class WikiNodePage(val page: WikiPage) : WikiNode {
  override val id = page.id
  override val displayOrder: String = page.displayOrder
  override val type = WikiNodeType.PAGE
  override val wikiId = page.wikiId
}

fun WikiFolder.toWikiNode(): WikiNode {
  return WikiNodeFolder(this)
}

fun WikiPage.toWikiNode(): WikiNode {
  return WikiNodePage(this)
}
