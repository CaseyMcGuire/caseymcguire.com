package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class AssetDisplayNameIsValid : ValidationRule<ReadOnlyEntClient, AssetWriteCandidate> {
  companion object {
    private const val MAX_DISPLAY_NAME_LENGTH = 255
  }

  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AssetWriteCandidate,
  ): ValidationDecision {
    if (item.displayName.isBlank()) {
      return ValidationDecision.Invalid("An asset needs a display name", field = "displayName")
    }

    if (item.displayName.length > MAX_DISPLAY_NAME_LENGTH) {
      return ValidationDecision.Invalid(
        "An asset's display name can be at most $MAX_DISPLAY_NAME_LENGTH characters",
        field = "displayName",
      )
    }

    return ValidationDecision.Valid
  }
}
