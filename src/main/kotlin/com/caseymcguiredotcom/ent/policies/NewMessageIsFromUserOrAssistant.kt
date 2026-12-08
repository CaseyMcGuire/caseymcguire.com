package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AiChatMessageWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.AiChatMessageRole
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class NewMessageIsFromUserOrAssistant : ValidationRule<ReadOnlyEntClient, AiChatMessageWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: AiChatMessageWriteCandidate,
  ): ValidationDecision {
    if (item.role == AiChatMessageRole.USER || item.role == AiChatMessageRole.ASSISTANT) {
      return ValidationDecision.Valid
    }
    return ValidationDecision.Invalid("A new message must be from the user or the assistant", field = "role")
  }
}
