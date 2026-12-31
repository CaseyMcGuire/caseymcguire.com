package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadata
import com.caseymcguiredotcom.ent.DocumentMetadataPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class DocumentMetadataPolicy(
  private val allowMetadataOfLoadableAssets: AllowMetadataOfLoadableAssets,
  private val allowNewMetadataOfLoadableAssets: AllowNewMetadataOfLoadableAssets,
) : EntityPolicy<DocumentMetadata, DocumentMetadataPolicyScope> {
  override fun configure(scope: DocumentMetadataPolicyScope) = scope.run {
    privacy {
      load(allowMetadataOfLoadableAssets)
      create(allowNewMetadataOfLoadableAssets)
    }
  }
}
