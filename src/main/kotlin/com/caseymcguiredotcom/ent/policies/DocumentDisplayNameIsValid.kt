package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadataWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class DocumentDisplayNameIsValid : ValidationRule<ReadOnlyEntClient, DocumentMetadataWriteCandidate> {
  companion object {
    private const val MAX_DISPLAY_NAME_LENGTH = 255
  }

  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: DocumentMetadataWriteCandidate,
  ): ValidationDecision {
    if (item.displayName.isBlank()) {
      return ValidationDecision.Invalid("A document needs a display name", field = "displayName")
    }

    if (item.displayName.length > MAX_DISPLAY_NAME_LENGTH) {
      return ValidationDecision.Invalid(
        "A document's display name can be at most $MAX_DISPLAY_NAME_LENGTH characters",
        field = "displayName",
      )
    }

    return ValidationDecision.Valid
  }
}
