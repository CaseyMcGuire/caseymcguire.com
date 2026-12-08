package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.PostPage
import com.caseymcguiredotcom.ent.EntClient
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import java.time.ZoneId

class QueryDataFetcherIntegrationTest @Autowired constructor(
  private val queryDataFetcher: QueryDataFetcher,
  entClient: EntClient,
) : AbstractIntegrationTest() {

  companion object {
    private const val MORE_THAN_EVERY_POST = 1_000_000
  }

  private val testUsers = TestUsers(entClient)

  @Test
  fun `the current user is null for an anonymous viewer`() {
    assertThat(queryDataFetcher.getCurrentUser()).isNull()
  }

  @Test
  fun `the current user is an admin when their stored role is admin`() {
    val admin = testUsers.logInAsAdmin()

    val currentUser = queryDataFetcher.getCurrentUser()

    assertThat(currentUser?.id).isEqualTo(admin.id)
    assertThat(currentUser?.email).isEqualTo(admin.email)
    assertThat(currentUser?.isAdmin).isTrue()
  }

  @Test
  fun `the current user is not an admin when they have no role`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(queryDataFetcher.getCurrentUser()?.isAdmin).isFalse()
  }

  @Test
  fun `register returns false for a signed-in user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(queryDataFetcher.register(testUsers.generateEmail(), "a password")).isFalse()
  }

  @Test
  fun `register returns true for an anonymous viewer`() {
    assertThat(queryDataFetcher.register(testUsers.generateEmail(), "a password")).isTrue()
  }

  @Test
  fun `post returns a post to an anonymous viewer, dated the day it was created in US Pacific time`() {
    testUsers.logInAsAdmin()
    val pacific = ZoneId.of("America/Los_Angeles")

    val earliestDate = LocalDate.now(pacific)
    val postId = createPost(title = "title", content = "contents")
    val latestDate = LocalDate.now(pacific)
    logOut()

    val post = queryDataFetcher.getPost(postId)

    assertThat(post?.id).isEqualTo(postId)
    assertThat(post?.title).isEqualTo("title")
    assertThat(post?.contents).isEqualTo("contents")
    assertThat(LocalDate.parse(post?.published_date)).isBetween(earliestDate, latestDate)
  }

  @Test
  fun `post returns null when no post has the id`() {
    assertThat(queryDataFetcher.getPost(Int.MAX_VALUE)).isNull()
  }

  @Test
  fun `createOrEditPost changes an existing post and returns the same id`() {
    testUsers.logInAsAdmin()
    val postId = createPost(title = "first title", content = "first contents")

    val editedPostId = queryDataFetcher.createOrEditPost(
      id = postId,
      title = "second title",
      content = "second contents",
    )

    val post = queryDataFetcher.getPost(postId)
    assertThat(editedPostId).isEqualTo(postId)
    assertThat(post?.title).isEqualTo("second title")
    assertThat(post?.contents).isEqualTo("second contents")
  }

  @Test
  fun `createOrEditPost returns null for an anonymous viewer`() {
    assertThat(queryDataFetcher.createOrEditPost(id = null, title = "title", content = "contents")).isNull()
  }

  @Test
  fun `createOrEditPost returns null for a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    assertThat(queryDataFetcher.createOrEditPost(id = null, title = "title", content = "contents")).isNull()
  }

  @Test
  fun `posts returns the newest posts first, one page at a time`() {
    testUsers.logInAsAdmin()
    val olderPostId = createPost(title = "older", content = "contents")
    val newerPostId = createPost(title = "newer", content = "contents")

    val firstPage = fetchPosts(count = 1, offset = 0)
    val secondPage = fetchPosts(count = 1, offset = 1)

    assertThat(firstPage.posts.map { it.id }).containsExactly(newerPostId)
    assertThat(secondPage.posts.map { it.id }).containsExactly(olderPostId)
  }

  @Test
  fun `posts says whether newer and older pages exist`() {
    testUsers.logInAsAdmin()
    createPost(title = "older", content = "contents")
    createPost(title = "newer", content = "contents")
    val numberOfPosts = fetchPosts(count = MORE_THAN_EVERY_POST, offset = 0).posts.size

    val newestPage = fetchPosts(count = 1, offset = 0)
    val middlePage = fetchPosts(count = 1, offset = 1)
    val oldestPage = fetchPosts(count = 1, offset = numberOfPosts - 1)

    assertThat(newestPage.hasPreviousPage).isFalse()
    assertThat(newestPage.hasNextPage).isTrue()
    assertThat(middlePage.hasPreviousPage).isTrue()
    assertThat(oldestPage.posts).hasSize(1)
    assertThat(oldestPage.hasPreviousPage).isTrue()
    assertThat(oldestPage.hasNextPage).isFalse()
  }

  private fun createPost(title: String, content: String): Int {
    return checkNotNull(queryDataFetcher.createOrEditPost(id = null, title = title, content = content))
  }

  private fun fetchPosts(count: Int, offset: Int): PostPage {
    return checkNotNull(queryDataFetcher.getPosts(count, offset))
  }
}
