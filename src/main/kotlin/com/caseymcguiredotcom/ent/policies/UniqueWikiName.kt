package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WikiWriteCandidate
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class UniqueWikiName : ValidationRule<ReadOnlyEntClient, WikiWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WikiWriteCandidate,
  ): ValidationDecision {
    val existingWiki = context.client.wikis.indexes
      .name(item.name)
      .find(context.readViewerContext)
      .getOrThrow()
    if (existingWiki != null) {
      return ValidationDecision.Invalid("Wiki with name \"${item.name}\" already exists", field = "name")
    }
    return ValidationDecision.Valid
  }
}
