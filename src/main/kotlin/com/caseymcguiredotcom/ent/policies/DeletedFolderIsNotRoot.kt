package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiFolderDeleteRuleInput
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class DeletedFolderIsNotRoot : ValidationRule<ReadOnlyEntClient, WikiFolderDeleteRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiFolderDeleteRuleInput,
  ): ValidationDecision {
    if (item.entity.isRoot) {
      return ValidationDecision.Invalid("A wiki's root folder cannot be deleted")
    }
    return ValidationDecision.Valid
  }
}
