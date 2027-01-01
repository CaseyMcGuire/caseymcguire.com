package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadata
import com.caseymcguiredotcom.ent.DocumentMetadataPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class DocumentMetadataPolicy(
  private val allowMetadataOfLoadableAssets: AllowMetadataOfLoadableAssets,
  private val allowNewMetadataOfLoadableAssets: AllowNewMetadataOfLoadableAssets,
  private val allowIfAdmin: AllowIfAdmin,
  private val allowUpdatingMetadataOfOwnAssets: AllowUpdatingMetadataOfOwnAssets,
  private val documentDisplayNameIsValid: DocumentDisplayNameIsValid,
  private val updatedDocumentDisplayNameIsValid: UpdatedDocumentDisplayNameIsValid,
  private val tableOfContentsIsValid: TableOfContentsIsValid,
  private val updatedTableOfContentsIsValid: UpdatedTableOfContentsIsValid,
) : EntityPolicy<DocumentMetadata, DocumentMetadataPolicyScope> {
  override fun configure(scope: DocumentMetadataPolicyScope) = scope.run {
    privacy {
      load(allowMetadataOfLoadableAssets)
      create(allowNewMetadataOfLoadableAssets)
      update(allowIfAdmin, allowUpdatingMetadataOfOwnAssets)
    }
    validation {
      create(documentDisplayNameIsValid, tableOfContentsIsValid)
      update(updatedDocumentDisplayNameIsValid, updatedTableOfContentsIsValid)
    }
  }
}
