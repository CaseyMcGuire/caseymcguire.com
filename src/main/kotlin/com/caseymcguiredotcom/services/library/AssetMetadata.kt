package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.DocumentMetadata
import entkt.runtime.query.requireLoaded

fun Asset.getLoadedMetadata(): DocumentMetadata {
  return edges.metadata.requireLoaded()
    ?: error("Asset $id has no document metadata")
}
