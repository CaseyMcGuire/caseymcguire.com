package com.caseymcguiredotcom.repositories

import models.Post
import generated.jooq.tables.Posts.Companion.POSTS
import generated.jooq.tables.pojos.PostsTableRow
import org.jooq.DSLContext
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.ZoneId

@Component
class PostRepository(val context: DSLContext) {

  fun getAfter(count: Int, id: Int): List<Post> {
    return context
      .select()
      .from(POSTS)
      .orderBy(POSTS.ID.desc())
      .offset(id)
      .limit(count)
      .fetch()
      .into(PostsTableRow::class.java)
      .map { Post(it) }
  }

  fun getAll(): List<Post> {
    return context
      .select()
      .from(POSTS)
      .orderBy(POSTS.ID.desc())
      .fetch()
      .into(PostsTableRow::class.java)
      .map { Post(it) }
  }

  fun get(id: Int): Post? {
    val posts = context
      .select()
      .from(POSTS)
      .where(POSTS.ID.eq(id))
      .fetchOne()
      ?.into(PostsTableRow::class.java) ?: return null
    return Post(posts)
  }

  fun save(userId: Int, title: String, content: String): Post? {
    val id = context
      .insertInto(POSTS, POSTS.USER_ID, POSTS.TITLE, POSTS.CONTENTS, POSTS.PUBLISHED_DATE)
      .values(userId, title, content, LocalDate.now(ZoneId.of("America/Los_Angeles")))
      .returningResult(POSTS.ID)
      .fetchOne()
      ?.component1()
      ?: return null
    return get(id)
  }

  fun update(postId: Int, title: String, content: String): Post? {
    val id =
      context
        .update(POSTS)
        .set(POSTS.TITLE, title)
        .set(POSTS.CONTENTS, content)
        .where(POSTS.ID.eq(postId))
        .returningResult(POSTS.ID)
        .fetchOne()
        ?.component1()
        ?: return null
    return get(id)
  }

}