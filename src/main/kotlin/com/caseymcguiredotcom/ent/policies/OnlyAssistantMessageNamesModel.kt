package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AiChatMessageWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class OnlyAssistantMessageNamesModel : ValidationRule<ReadOnlyEntClient, AiChatMessageWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AiChatMessageWriteCandidate,
  ): ValidationDecision {
    if (item.model != null && item.role != AiChatMessageRole.ASSISTANT) {
      return ValidationDecision.Invalid("Only an assistant message can name a model", field = "model")
    }
    return ValidationDecision.Valid
  }
}
