package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class UpdatedAssetDisplayNameIsValid(
  private val assetDisplayNameIsValid: AssetDisplayNameIsValid,
) : ValidationRule<ReadOnlyEntClient, AssetUpdateRuleInput> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AssetUpdateRuleInput,
  ): ValidationDecision {
    return assetDisplayNameIsValid.validate(context, item.candidate)
  }
}
