package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadataUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class UpdatedDocumentDisplayNameIsValid(
  private val documentDisplayNameIsValid: DocumentDisplayNameIsValid,
) : ValidationRule<ReadOnlyEntClient, DocumentMetadataUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: DocumentMetadataUpdateRuleInput,
  ): ValidationDecision {
    return documentDisplayNameIsValid.validate(context, item.candidate)
  }
}
