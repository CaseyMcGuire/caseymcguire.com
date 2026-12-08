package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.types.Movie
import com.caseymcguiredotcom.codegen.graphql.types.Post
import com.caseymcguiredotcom.codegen.graphql.types.PostPage
import com.caseymcguiredotcom.codegen.graphql.types.User
import com.caseymcguiredotcom.ent.Post as PostEntity
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.services.PostService
import com.caseymcguiredotcom.services.SessionService
import com.caseymcguiredotcom.services.UserService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class QueryDataFetcher(
  val userService: UserService,
  val postService: PostService,
  val sessionService: SessionService
) {

  @DgsQuery(field = "currentUser")
  fun getCurrentUser(): User? {
    val loggedInUser = sessionService.findLoggedInUser() ?: return null
    return User(
      email = loggedInUser.email,
      id = loggedInUser.id,
      isAdmin = loggedInUser.role == Role.ADMIN,
    )
  }

  @DgsQuery(field = "post")
  fun getPost(id: Int): Post? {
    val post = postService.getPostsById(id) ?: return null
    return post.toGraphqlType()
  }

  @DgsQuery(field = "posts")
  fun getPosts(count: Int, offset: Int): PostPage? {
    // we get one more to determine if we should paginate
    val posts = postService.getPostsAfter(count + 1, offset).map { it.toGraphqlType() }
    val displayedPosts = if (posts.size == count + 1) posts.dropLast(1) else posts
    return PostPage(posts = displayedPosts, hasNextPage = posts.size == count + 1, hasPreviousPage = offset != 0)
  }

  @DgsMutation(field = "createOrEditPost")
  fun createOrEditPost(id: Int?, title: String, content: String): Int? {
    val post = postService.savePost(id, title, content)
    return post?.id
  }

  @DgsMutation
  fun register(email: String, password: String): Boolean {
    return userService.registerUser(email, password)
  }

  private fun PostEntity.toGraphqlType(): Post {
    return Post(
      id = id,
      contents = checkNotNull(contents) { "Post $id has no contents" },
      published_date = publishedDate.toString(),
      title = checkNotNull(title) { "Post $id has no title" },
    )
  }
}