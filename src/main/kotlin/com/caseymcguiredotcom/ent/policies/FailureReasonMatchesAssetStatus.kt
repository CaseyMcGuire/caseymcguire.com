package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.AssetStatus
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class FailureReasonMatchesAssetStatus : ValidationRule<ReadOnlyEntClient, AssetUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AssetUpdateRuleInput,
  ): ValidationDecision {
    val isFailed = item.candidate.status == AssetStatus.FAILED
    val hasFailureReason = item.candidate.failureReason != null

    if (isFailed && !hasFailureReason) {
      return ValidationDecision.Invalid("A failed asset needs a failure reason", field = "failureReason")
    }

    if (!isFailed && hasFailureReason) {
      return ValidationDecision.Invalid("Only a failed asset can have a failure reason", field = "failureReason")
    }

    return ValidationDecision.Valid
  }
}
