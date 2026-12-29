package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class AssetStatusChangeIsAllowed : ValidationRule<ReadOnlyEntClient, AssetUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AssetUpdateRuleInput,
  ): ValidationDecision {
    val currentStatus = item.before.status
    val nextStatus = item.candidate.status

    if (nextStatus == currentStatus || currentStatus.canChangeTo(nextStatus)) {
      return ValidationDecision.Valid
    }
    return ValidationDecision.Invalid(
      "An asset cannot go from $currentStatus to $nextStatus",
      field = "status",
    )
  }
}
