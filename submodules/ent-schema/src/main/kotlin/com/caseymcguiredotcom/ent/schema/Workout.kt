package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema

class Workout : EntSchema(
  "workout",
  clientName = "workouts",
  comment = "A workout session logged by a user, made up of sets.",
) {
  override val id = EntId.int()

  val user by belongsTo<User>("user_id", constraintName = "fk_user")

  val description by string("description")
    .nullable()

  val createdAt by instant("created_at")
    .immutable()

  val updatedAt by instant("updated_at")

  val sets by hasMany<WorkoutSet>()
}
