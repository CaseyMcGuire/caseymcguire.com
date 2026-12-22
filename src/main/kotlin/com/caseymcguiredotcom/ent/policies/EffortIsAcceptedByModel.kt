package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AiChatMessageWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class EffortIsAcceptedByModel : ValidationRule<ReadOnlyEntClient, AiChatMessageWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AiChatMessageWriteCandidate,
  ): ValidationDecision {
    val effort = item.effort
      ?: return ValidationDecision.Valid

    val model = item.model
      ?: return ValidationDecision.Invalid("An effort needs a model", field = "effort")

    if (effort !in model.acceptedEfforts) {
      return ValidationDecision.Invalid("${model.name} does not accept the effort \"$effort\"", field = "effort")
    }
    return ValidationDecision.Valid
  }
}
