package com.caseymcguiredotcom.ent.schema

import kotlinx.serialization.Serializable

/** One entry of a document's table of contents, such as a part, a chapter or a section. */
@Serializable
data class TableOfContentsEntry(
  /** The entry's heading. */
  val title: String,

  /**
   * The page the entry starts on, counting from 1. Null when the entry points at no page, or the
   * document's format has no pages.
   */
  val pageNumber: Int?,

  /** The entries nested under this one, in reading order. */
  val children: List<TableOfContentsEntry>,
)
