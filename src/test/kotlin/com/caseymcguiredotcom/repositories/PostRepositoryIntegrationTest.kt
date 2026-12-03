package com.caseymcguiredotcom.repositories

import com.caseymcguiredotcom.AbstractIntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class PostRepositoryIntegrationTest @Autowired constructor(
  private val postRepository: PostRepository,
  private val userRepository: UserRepository,
) : AbstractIntegrationTest() {

  @Test
  fun `saves a post dated today in US Pacific time`() {
    val email = "author-${UUID.randomUUID()}@example.com"
    userRepository.save(email, "hashed-password")
    val author = userRepository.findByUsername(email)!!
    val pacific = ZoneId.of("America/Los_Angeles")

    val before = LocalDate.now(pacific)
    val post = postRepository.save(author.getId(), "title", "contents")
    val after = LocalDate.now(pacific)

    assertThat(post).isNotNull
    assertThat(post!!.getPublishedDate()).isBetween(before, after)
  }
}
