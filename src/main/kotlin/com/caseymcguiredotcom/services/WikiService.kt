package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.db.models.wiki.WikiNode
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.EntTransactionClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.query.WikiGlobalId
import com.caseymcguiredotcom.lib.LexoRank
import com.caseymcguiredotcom.lib.Time
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.repositories.wiki.WikiRepository
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.TransactionResult
import entkt.runtime.result.TransactionScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class WikiService(
  private val entClient: EntClient,
  private val wikiRepository: WikiRepository,
  private val sessionService: SessionService,
  private val time: Time
) {
  fun getWikiByName(name: String): Wiki? {
    return entClient.wikis.indexes
      .name(name)
      .find(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getWikiById(id: Int): Wiki? {
    return entClient.wikis
      .findById(sessionService.getViewerContext(), id)
      .getOrThrow()
  }

  fun updateWikiPage(
    pageId: Int,
    name: String,
    content: String
  ): WikiPage {
    return entClient.wikiPages
      .update(pageId) {
        this.name = name
        this.content = content
        this.updatedAt = time.now().toInstant()
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()
  }

  fun updateWikiPageName(
    pageId: Int,
    name: String
  ): WikiPage {
    return entClient.wikiPages
      .update(pageId) {
        this.name = name
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()
  }

  fun updateWikiFolderName(
    folderId: Int,
    name: String
  ): WikiFolder {
    return entClient.wikiFolders
      .update(folderId) {
        this.name = name
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()
  }

  fun createWiki(name: String): Wiki {
    val viewerContext = sessionService.getViewerContext()
    return entClient
      .withTransaction { tx ->
        val wiki = tx.wikis
          .create(name = name)
          .saveAndLoad(viewerContext)
          .orRollback()
        createRootFolder(tx, wiki, viewerContext)
        wiki
      }
      .getOrThrowAppException()
  }

  fun createWikiFolder(wikiId: Int, folderName: String, parentFolderId: Int?): WikiFolder {
    val viewerContext = sessionService.getViewerContext()
    val resolvedParentFolderId = resolveFolderId(wikiId, parentFolderId)
    return entClient
      .withTransaction { tx ->
        lockFolder(tx, resolvedParentFolderId, viewerContext)
          ?: throw EntityNotFoundException("Folder $resolvedParentFolderId not found")
        val childDisplayOrders = fetchChildDisplayOrders(tx, wikiId, resolvedParentFolderId, viewerContext)
        tx.wikiFolders
          .create(
            name = folderName,
            displayOrder = LexoRank.calculateNext(childDisplayOrders.maxOrNull()),
            wikiId = wikiId,
          ) {
            this.parentFolderId = resolvedParentFolderId
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  fun createWikiPage(wikiId: Int, pageName: String, parentFolderId: Int?): WikiPage {
    val viewerContext = sessionService.getViewerContext()
    val resolvedParentFolderId = resolveFolderId(wikiId, parentFolderId)
    return entClient
      .withTransaction { tx ->
        lockFolder(tx, resolvedParentFolderId, viewerContext)
          ?: throw EntityNotFoundException("Folder $resolvedParentFolderId not found")
        val childDisplayOrders = fetchChildDisplayOrders(tx, wikiId, resolvedParentFolderId, viewerContext)
        val now = time.now().toInstant()
        tx.wikiPages
          .create(
            name = pageName,
            content = "",
            displayOrder = LexoRank.calculateNext(childDisplayOrders.maxOrNull()),
            createdAt = now,
            updatedAt = now,
            wikiId = wikiId,
            parentFolderId = resolvedParentFolderId,
          )
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  fun deleteFolder(folderId: Int) {
    val viewerContext = sessionService.getViewerContext()
    entClient
      .withTransaction { tx ->
        lockFolder(tx, folderId, viewerContext)
        tx.wikiFolders
          .deleteById(viewerContext, folderId)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  fun deletePage(pageId: Int) {
    val wasDeleted = entClient.wikiPages
      .deleteById(sessionService.getViewerContext(), pageId)
      .getOrThrowAppException()
    if (!wasDeleted) {
      error("No page with id: $pageId")
    }
  }

  @Transactional
  fun moveFolder(
    wikiId: Int,
    folderId: Int,
    destinationFolderId: Int,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?
  ): WikiFolder {
    checkUserHasPermission()
    wikiRepository.moveWikiFolder(
      wikiId,
      folderId,
      destinationFolderId,
      beforeSiblingId,
      afterSiblingId
    )
    return fetchFolder(folderId)
  }

  @Transactional
  fun movePage(
    wikiId: Int,
    pageId: Int,
    destinationFolderId: Int,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?
  ): WikiPage {
    checkUserHasPermission()
    wikiRepository.moveWikiPage(
      wikiId,
      pageId,
      destinationFolderId,
      beforeSiblingId,
      afterSiblingId
    )
    return fetchWikiPage(pageId)
  }

  fun getChildrenOfParentFolders(folderIds: Set<Int>): Map<Int, List<WikiNode>> {
    val foldersByParentId = fetchChildFolders(folderIds).groupBy { it.parentFolderId }
    val pagesByParentId = fetchChildPages(folderIds).groupBy { it.parentFolderId }
    return folderIds.associateWith { folderId ->
      val folderNodes = foldersByParentId[folderId].orEmpty().map { it.toWikiNode() }
      val pageNodes = pagesByParentId[folderId].orEmpty().map { it.toWikiNode() }
      (folderNodes + pageNodes).sortedBy { it.displayOrder }
    }
  }

  fun getFolderById(folderId: Int): WikiFolder? {
    return entClient.wikiFolders
      .findById(sessionService.getViewerContext(), folderId)
      .getOrThrow()
  }

  fun getChildrenOfRootFolder(wikiId: Int): List<WikiNode> {
    val rootFolder = getRootFolderByWikiId(wikiId) ?:
      error("No root folder found for wiki $wikiId")
    return getChildrenOfParentFolders(setOf(rootFolder.id)).getValue(rootFolder.id)
  }

  fun getRootFolderByWikiId(wikiId: Int): WikiFolder? {
    return entClient.wikiFolders
      .query {
        where(WikiFolder.wikiId eq wikiId)
        where(WikiFolder.isRoot eq true)
      }
      .firstOrNull(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun getWikiPageById(pageId: Int): WikiPage? {
    return entClient.wikiPages
      .findById(sessionService.getViewerContext(), pageId)
      .getOrThrow()
  }

  fun getWikis(afterId: Int?, num: Int): List<Wiki> {
    return entClient.wikis
      .query {
        if (afterId != null) {
          where(Wiki.id lt afterId)
        }
        orderBy(Wiki.id.desc())
        limit(num)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  private fun fetchChildFolders(parentFolderIds: Set<Int>): List<WikiFolder> {
    return entClient.wikiFolders
      .query {
        where(WikiFolder.parentFolderId `in` parentFolderIds)
        orderBy(WikiFolder.id.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  private fun fetchChildPages(parentFolderIds: Set<Int>): List<WikiPage> {
    return entClient.wikiPages
      .query {
        where(WikiPage.parentFolderId `in` parentFolderIds)
        orderBy(WikiPage.id.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  private fun TransactionScope.createRootFolder(
    tx: EntTransactionClient,
    wiki: Wiki,
    viewerContext: ViewerContext<AppViewer>,
  ) {
    tx.wikiFolders
      .create(
        name = UUID.randomUUID().toString(),
        displayOrder = "a",
        wikiId = wiki.id,
      ) {
        isRoot = true
      }
      .save(viewerContext)
      .orRollback()
  }

  private fun TransactionScope.lockFolder(
    tx: EntTransactionClient,
    folderId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): WikiFolder? {
    return tx.wikiFolders
      .query {
        where(WikiFolder.id eq folderId)
      }
      .forUpdate()
      .firstOrNull(viewerContext)
      .orRollback()
  }

  private fun TransactionScope.fetchChildDisplayOrders(
    tx: EntTransactionClient,
    wikiId: Int,
    parentFolderId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): List<String> {

    val childFolders = tx.wikiFolders
      .query {
        where(WikiFolder.wikiId eq wikiId)
        where(WikiFolder.parentFolderId eq parentFolderId)
      }
      .all(viewerContext)
      .orRollback()

    val childPages = tx.wikiPages
      .query {
        where(WikiPage.wikiId eq wikiId)
        where(WikiPage.parentFolderId eq parentFolderId)
      }
      .all(viewerContext)
      .orRollback()

    return childFolders.map { it.displayOrder } + childPages.map { it.displayOrder }
  }

  private fun <T> MutationResult<T>.getOrThrowAppException(): T {
    if (this is MutationResult.Failed) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun <T> TransactionResult<T>.getOrThrowAppException(): T {
    if (this is TransactionResult.Failed && isRefusal(exception)) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun isRefusal(exception: Exception): Boolean {
    return exception is EntMutationPrivacyDeniedException || exception is EntValidationException
  }

  private fun toAppException(exception: Exception): Exception {
    return when (exception) {
      is EntMutationPrivacyDeniedException -> buildAccessException()
      is EntValidationException -> InvalidInputException(exception.violations.first().message)
      else -> exception
    }
  }

  private fun buildAccessException(): Exception {
    if (sessionService.getLoggedInUserId() == null) {
      return UserNotLoggedInException()
    }
    return PermissionDeniedException("Admin access required")
  }

  private fun fetchFolder(folderId: Int): WikiFolder {
    return getFolderById(folderId)
      ?: error("Wiki folder $folderId not found")
  }

  private fun fetchWikiPage(pageId: Int): WikiPage {
    return getWikiPageById(pageId)
      ?: error("Wiki page $pageId not found")
  }

  private fun resolveFolderId(wikiId: Int, providedFolderId: Int?): Int {
    return if (providedFolderId != null) {
      providedFolderId
    } else {
      getRootFolderByWikiId(wikiId)?.id
        ?: error("Integrity Error: Wiki $wikiId has no root folder")
    }
  }

  private fun checkUserHasPermission() {
    sessionService.requireAdmin()
  }
}
