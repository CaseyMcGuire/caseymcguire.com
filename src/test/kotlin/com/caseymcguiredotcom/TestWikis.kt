package com.caseymcguiredotcom

import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import entkt.runtime.privacy.ViewerContext
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class TestWikis(
  private val entClient: EntClient,
) {
  private val setupContext = ViewerContext.privacyBypass_DANGEROUS("test wiki setup")

  fun generateWikiName(): String {
    return "wiki-${UUID.randomUUID()}"
  }

  fun createWiki(): Wiki {
    return entClient.wikis
      .create(name = generateWikiName())
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createRootFolder(wiki: Wiki): WikiFolder {
    return entClient.wikiFolders
      .create(
        name = UUID.randomUUID().toString(),
        displayOrder = "a",
        wikiId = wiki.id,
      ) {
        isRoot = true
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createFolder(parent: WikiFolder, displayOrder: String = "a", name: String = "folder"): WikiFolder {
    return entClient.wikiFolders
      .create(
        name = name,
        displayOrder = displayOrder,
        wikiId = parent.wikiId,
      ) {
        parentFolderId = parent.id
      }
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun createPage(
    folder: WikiFolder,
    displayOrder: String = "a",
    name: String = "page",
    content: String = "",
  ): WikiPage {
    val now = Instant.now()
    return entClient.wikiPages
      .create(
        name = name,
        content = content,
        displayOrder = displayOrder,
        createdAt = now,
        updatedAt = now,
        wikiId = folder.wikiId,
        parentFolderId = folder.id,
      )
      .saveAndLoad(setupContext)
      .getOrThrow()
  }

  fun findWiki(wikiId: Int): Wiki? {
    return entClient.wikis
      .findById(setupContext, wikiId)
      .getOrThrow()
  }

  fun findFolder(folderId: Int): WikiFolder? {
    return entClient.wikiFolders
      .findById(setupContext, folderId)
      .getOrThrow()
  }

  fun findPage(pageId: Int): WikiPage? {
    return entClient.wikiPages
      .findById(setupContext, pageId)
      .getOrThrow()
  }

  fun fetchWikisNamed(name: String): List<Wiki> {
    return entClient.wikis
      .query {
        where(Wiki.name eq name)
      }
      .all(setupContext)
      .getOrThrow()
  }

  fun fetchPagesIn(folder: WikiFolder): List<WikiPage> {
    return entClient.wikiPages
      .query {
        where(WikiPage.parentFolderId eq folder.id)
        orderBy(WikiPage.id.asc())
      }
      .all(setupContext)
      .getOrThrow()
  }
}
