package com.caseymcguiredotcom.db.models.wiki

import com.caseymcguiredotcom.graphql.query.WikiGlobalId

/** Where a moved page or folder goes among the items of its destination folder. */
sealed interface WikiPlacement {
  companion object {
    fun afterOrFirst(sibling: WikiGlobalId?): WikiPlacement {
      if (sibling == null) {
        return First
      }

      return After(sibling)
    }
  }

  data object First : WikiPlacement

  /** Directly after the given page or folder, which must be in the destination folder. */
  data class After(val sibling: WikiGlobalId) : WikiPlacement
}
