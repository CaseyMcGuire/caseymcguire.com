package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.context.SecurityContextHolder
import java.time.LocalDate
import java.time.ZoneId

class PostServiceIntegrationTest @Autowired constructor(
  private val postService: PostService,
  private val entClient: EntClient,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("PostServiceIntegrationTest setup")

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `returns a post by id to an anonymous viewer`() {
    val postId = createPost(title = "title", contents = "contents")

    val post = postService.getPostsById(postId)

    assertThat(post?.title).isEqualTo("title")
    assertThat(post?.contents).isEqualTo("contents")
  }

  @Test
  fun `returns null when no post has the id`() {
    assertThat(postService.getPostsById(Int.MAX_VALUE)).isNull()
  }

  @Test
  fun `lists all posts newest first`() {
    val olderPostId = createPost()
    val newerPostId = createPost()

    val postIds = postService.getPosts().map { it.id }

    assertThat(postIds.take(2)).containsExactly(newerPostId, olderPostId)
  }

  @Test
  fun `pages through posts newest first`() {
    val oldestPostId = createPost()
    val middlePostId = createPost()
    createPost()

    val postIds = postService.getPostsAfter(count = 2, offset = 1).map { it.id }

    assertThat(postIds).containsExactly(middlePostId, oldestPostId)
  }

  @Test
  fun `creates a post for an admin and returns it`() {
    val admin = testUsers.createUser(role = Role.ADMIN)
    testUsers.logInAs(admin)

    val post = postService.savePost(id = null, title = "title", content = "contents")

    assertThat(post?.title).isEqualTo("title")
    assertThat(post?.contents).isEqualTo("contents")
    assertThat(post?.userId).isEqualTo(admin.id)
  }

  @Test
  fun `dates a new post today in US Pacific time`() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))
    val pacific = ZoneId.of("America/Los_Angeles")

    val before = LocalDate.now(pacific)
    val post = postService.savePost(id = null, title = "title", content = "contents")
    val after = LocalDate.now(pacific)

    assertThat(post?.publishedDate).isBetween(before, after)
  }

  @Test
  fun `updates a post for an admin and returns it`() {
    val postId = createPost(title = "old title", contents = "old contents")
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))

    val post = postService.savePost(id = postId, title = "new title", content = "new contents")

    assertThat(post?.id).isEqualTo(postId)
    assertThat(post?.title).isEqualTo("new title")
    assertThat(post?.contents).isEqualTo("new contents")
  }

  @Test
  fun `returns null when an admin updates a post that does not exist`() {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))

    val post = postService.savePost(id = Int.MAX_VALUE, title = "title", content = "contents")

    assertThat(post).isNull()
  }

  @Test
  fun `does not save a post for an anonymous viewer`() {
    val postId = createPost(title = "old title", contents = "old contents")

    assertThat(postService.savePost(id = null, title = "title", content = "contents")).isNull()
    assertThat(postService.savePost(id = postId, title = "new title", content = "new contents")).isNull()
    assertThat(postService.getPostsById(postId)?.title).isEqualTo("old title")
  }

  @Test
  fun `does not save a post for a viewer who is not an admin`() {
    val postId = createPost(title = "old title", contents = "old contents")
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(postService.savePost(id = null, title = "title", content = "contents")).isNull()
    assertThat(postService.savePost(id = postId, title = "new title", content = "new contents")).isNull()
    assertThat(postService.getPostsById(postId)?.title).isEqualTo("old title")
  }

  @Test
  fun `checks the role stored in the database, not the one captured at sign-in`() {
    val formerAdmin = testUsers.createUser(role = null)
    testUsers.logInAs(formerAdmin, sessionRole = Role.ADMIN)

    val post = postService.savePost(id = null, title = "title", content = "contents")

    assertThat(post).isNull()
  }

  private fun createPost(title: String = "title", contents: String = "contents"): Int {
    val author = testUsers.createUser(role = null)
    val post = entClient.posts
      .create(
        publishedDate = LocalDate.now(),
        userId = author.id,
      ) {
        this.title = title
        this.contents = contents
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
    return post.id
  }
}
