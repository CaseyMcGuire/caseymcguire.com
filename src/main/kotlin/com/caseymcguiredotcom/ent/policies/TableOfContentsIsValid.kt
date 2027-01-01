package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.DocumentMetadataWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class TableOfContentsIsValid : ValidationRule<ReadOnlyEntClient, DocumentMetadataWriteCandidate> {
  companion object {
    private const val MAX_TITLE_LENGTH = 500
    private const val FIELD = "tableOfContents"
  }

  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: DocumentMetadataWriteCandidate,
  ): ValidationDecision {
    val entries = item.tableOfContents
      ?: return ValidationDecision.Valid

    return findProblem(entries)
      ?: ValidationDecision.Valid
  }

  private fun findProblem(entries: List<TableOfContentsEntry>): ValidationDecision.Invalid? {
    return entries.firstNotNullOfOrNull { entry ->
      findProblemWithEntry(entry)
        ?: findProblem(entry.children)
    }
  }

  private fun findProblemWithEntry(entry: TableOfContentsEntry): ValidationDecision.Invalid? {
    if (entry.title.isBlank()) {
      return ValidationDecision.Invalid("Every table of contents entry needs a title", field = FIELD)
    }

    if (entry.title.length > MAX_TITLE_LENGTH) {
      return ValidationDecision.Invalid(
        "A table of contents entry's title can be at most $MAX_TITLE_LENGTH characters",
        field = FIELD,
      )
    }

    val pageNumber = entry.pageNumber
    val hasPageBeforeTheFirst = pageNumber != null && pageNumber < 1

    if (hasPageBeforeTheFirst) {
      return ValidationDecision.Invalid("A table of contents entry's page number must be 1 or more", field = FIELD)
    }

    return null
  }
}
