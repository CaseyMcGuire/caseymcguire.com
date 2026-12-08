package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

enum class ExerciseType { DUMBBELL_BENCH_PRESS, NULL }

enum class UnitOfMass { KG, LB }

class WorkoutSet : EntSchema(
  "workout_set",
  clientName = "workoutSets",
  comment = "One set in a workout: an exercise performed for a number of reps at a particular weight.",
) {
  override val id = EntId.int()

  val workout by belongsTo<Workout>("workout_id", constraintName = "fk_workout")
    .inverse(Workout::sets)

  val description by string("description")
    .nullable()

  val exerciseType by enum<ExerciseType>("exercise_type")
    .comment("The exercise performed. Superseded by exercise; new sets hold NULL.")

  val numReps by int("num_reps")

  val weight by int("weight")
    .comment("The weight lifted, in the unit named by unitOfMass.")

  val unitOfMass by enum<UnitOfMass>("unit_of_mass")

  val createdAt by instant("created_at")
    .immutable()

  val updatedAt by instant("updated_at")

  val exercise by belongsTo<Exercise>("exercise_id", constraintName = "fk_exercise")
    .nullable()
    .onDelete(OnDelete.NO_ACTION)
}
