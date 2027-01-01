package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadataUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class UpdatedTableOfContentsIsValid(
  private val tableOfContentsIsValid: TableOfContentsIsValid,
) : ValidationRule<ReadOnlyEntClient, DocumentMetadataUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: DocumentMetadataUpdateRuleInput,
  ): ValidationDecision {
    return tableOfContentsIsValid.validate(context, item.candidate)
  }
}
