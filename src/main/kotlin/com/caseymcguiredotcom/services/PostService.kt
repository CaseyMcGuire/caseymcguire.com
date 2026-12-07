package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Post
import entkt.runtime.result.EntMutationException
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntTargetAbsentException
import entkt.runtime.result.MutationResult
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.ZoneId

@Service
class PostService(
  private val entClient: EntClient,
  private val sessionService: SessionService
) {

  fun getPosts(): List<Post> {
    return entClient.posts
      .query {
        orderBy(Post.id.desc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getPostsAfter(count: Int, offset: Int): List<Post> {
    return entClient.posts
      .query {
        orderBy(Post.id.desc())
        offset(offset)
        limit(count)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getPostsById(id: Int): Post? {
    return entClient.posts
      .findById(sessionService.getViewerContext(), id)
      .getOrThrow()
  }


  fun savePost(id: Int?, title: String, content: String): Post? {
    if (id != null) {
      return updatePost(id, title, content)
    }
    return createPost(title, content)
  }

  private fun createPost(title: String, content: String): Post? {
    val author = sessionService.getLoggedInUser() ?: return null
    return entClient.posts
      .create(
        publishedDate = LocalDate.now(ZoneId.of("America/Los_Angeles")),
        userId = author.getId(),
      ) {
        this.title = title
        this.contents = content
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrNullWhenDeniedOrMissing()
  }

  private fun updatePost(id: Int, title: String, content: String): Post? {
    return entClient.posts
      .update(id) {
        this.title = title
        this.contents = content
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrNullWhenDeniedOrMissing()
  }

  private fun MutationResult<Post>.getOrNullWhenDeniedOrMissing(): Post? {
    if (this is MutationResult.Failed && isDenialOrMissingPost(exception)) {
      return null
    }
    return getOrThrow()
  }

  private fun isDenialOrMissingPost(exception: EntMutationException): Boolean {
    return exception is EntMutationPrivacyDeniedException || exception is EntTargetAbsentException
  }

}
