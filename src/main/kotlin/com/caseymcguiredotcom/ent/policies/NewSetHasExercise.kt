package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.WorkoutSetWriteCandidate
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class NewSetHasExercise : ValidationRule<ReadOnlyEntClient, WorkoutSetWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: WorkoutSetWriteCandidate,
  ): ValidationDecision {
    if (item.exerciseId == null) {
      return ValidationDecision.Invalid("A new set needs an exercise", field = "exerciseId")
    }
    return ValidationDecision.Valid
  }
}
