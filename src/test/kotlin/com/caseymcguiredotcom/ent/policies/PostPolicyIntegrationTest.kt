package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Post
import com.caseymcguiredotcom.ent.User
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate

class PostPolicyIntegrationTest @Autowired constructor(
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test post setup")

  @Test
  fun `an anonymous viewer can load a post`() {
    val post = createPost()

    val loadedPost = entClient.posts
      .findById(testUsers.anonymousViewerContext, post.id)
      .getOrThrow()

    assertThat(loadedPost).isEqualTo(post)
  }

  @Test
  fun `an admin can create and edit a post`() {
    val admin = testUsers.createUser(role = Role.ADMIN)

    val post = savePostBy(admin, testUsers.viewerContextFor(admin)).getOrThrow()
    entClient.posts
      .update(post.id) {
        title = "edited title"
      }
      .save(testUsers.viewerContextFor(admin))
      .getOrThrow()

    assertThat(findPost(post.id)?.title).isEqualTo("edited title")
  }

  @Test
  fun `the AI agent cannot create or edit a post`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val existingPost = createPost()

    val createResult = savePostBy(admin, testUsers.aiAgentViewerContext)
    val editResult = entClient.posts
      .update(existingPost.id) {
        title = "edited title"
      }
      .save(testUsers.aiAgentViewerContext)

    assertWriteDenied(createResult)
    assertWriteDenied(editResult)
    assertThat(findPost(existingPost.id)?.title).isEqualTo(existingPost.title)
  }

  @Test
  fun `a user who is not an admin cannot create or edit a post`() {
    val user = testUsers.createUser(role = null)
    val existingPost = createPost()

    val createResult = savePostBy(user, testUsers.viewerContextFor(user))
    val editResult = entClient.posts
      .update(existingPost.id) {
        title = "edited title"
      }
      .save(testUsers.viewerContextFor(user))

    assertWriteDenied(createResult)
    assertWriteDenied(editResult)
    assertThat(fetchPostsBy(user)).isEmpty()
    assertThat(findPost(existingPost.id)).isEqualTo(existingPost)
  }

  @Test
  fun `an anonymous viewer cannot create or edit a post`() {
    val author = testUsers.createUser(role = Role.ADMIN)
    val existingPost = createPost()

    val createResult = savePostBy(author, testUsers.anonymousViewerContext)
    val editResult = entClient.posts
      .update(existingPost.id) {
        title = "edited title"
      }
      .save(testUsers.anonymousViewerContext)

    assertWriteDenied(createResult)
    assertWriteDenied(editResult)
    assertThat(fetchPostsBy(author)).isEmpty()
    assertThat(findPost(existingPost.id)).isEqualTo(existingPost)
  }

  @Test
  fun `nobody can delete a post, not even an admin`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    val post = createPost()

    val result = entClient.posts.deleteById(testUsers.viewerContextFor(admin), post.id)

    assertWriteDenied(result)
    assertThat(findPost(post.id)).isEqualTo(post)
  }

  private fun createPost(): Post {
    return savePostBy(testUsers.createUser(role = null), setupContext).getOrThrow()
  }

  private fun savePostBy(author: User, viewerContext: ViewerContext<AppViewer>): MutationResult<Post> {
    return entClient.posts
      .create(
        publishedDate = LocalDate.now(),
        userId = author.id,
      ) {
        title = "title"
        contents = "contents"
      }
      .saveAndLoad(viewerContext)
  }

  private fun findPost(postId: Int): Post? {
    return entClient.posts
      .findById(setupContext, postId)
      .getOrThrow()
  }

  private fun fetchPostsBy(author: User): List<Post> {
    return entClient.posts
      .query {
        where(Post.userId eq author.id)
      }
      .all(setupContext)
      .getOrThrow()
  }
}
