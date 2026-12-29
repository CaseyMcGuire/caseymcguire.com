package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetWriteCandidate
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class NewAssetIsPending : ValidationRule<ReadOnlyEntClient, AssetWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AssetWriteCandidate,
  ): ValidationDecision {
    if (item.status != AssetStatus.PENDING) {
      return ValidationDecision.Invalid("A new asset starts as PENDING", field = "status")
    }
    return ValidationDecision.Valid
  }
}
