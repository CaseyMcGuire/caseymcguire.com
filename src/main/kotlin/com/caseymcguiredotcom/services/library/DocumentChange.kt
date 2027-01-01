package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry

sealed interface DocumentChange {
  data class SetDisplayName(val displayName: String) : DocumentChange

  data class SetTableOfContents(val tableOfContents: List<TableOfContentsEntry>) : DocumentChange
}
