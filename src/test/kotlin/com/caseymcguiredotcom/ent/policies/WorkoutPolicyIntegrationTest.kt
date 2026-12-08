package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Workout
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant

class WorkoutPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @Test
  fun `an admin cannot create a workout for another user`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val otherUser = testUsers.createUser(role = Role.ADMIN)
    val now = Instant.now()

    val result = entClient.workouts
      .create(
        createdAt = now,
        updatedAt = now,
        userId = otherUser.id,
      )
      .save(testUsers.viewerContextFor(admin))

    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception)
      .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
    assertThat(fetchWorkoutsOf(otherUser.id)).isEmpty()
  }

  private fun fetchWorkoutsOf(userId: Int): List<Workout> {
    return entClient.workouts
      .query {
        where(Workout.userId eq userId)
      }
      .all(ViewerContext.privacyBypass_DANGEROUS("test assertion"))
      .getOrThrow()
  }
}
