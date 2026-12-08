package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.Exercise
import com.caseymcguiredotcom.ent.ExerciseWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.validation.ValidationDecision
import entkt.runtime.validation.ValidationRule
import entkt.runtime.validation.ValidationRuleContext
import org.springframework.stereotype.Component

@Component
class UniqueExerciseName : ValidationRule<ReadOnlyEntClient, ExerciseWriteCandidate> {
  override fun validate(
    context: ValidationRuleContext<ReadOnlyEntClient>,
    item: ExerciseWriteCandidate,
  ): ValidationDecision {
    val existingExercise = context.client.exercises
      .query {
        where(Exercise.name eq item.name)
      }
      .firstOrNull(context.readViewerContext)
      .getOrThrow()
    if (existingExercise != null) {
      return ValidationDecision.Invalid("An exercise with name ${item.name} already exists", field = "name")
    }
    return ValidationDecision.Valid
  }
}
