package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.db.models.wiki.WikiNode
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.query.WikiGlobalId
import com.caseymcguiredotcom.lib.exceptions.DuplicateEntityException
import com.caseymcguiredotcom.repositories.wiki.WikiRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class WikiService(
  private val entClient: EntClient,
  private val wikiRepository: WikiRepository,
  private val sessionService: SessionService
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

  @Transactional
  fun updateWikiPage(
    pageId: Int,
    name: String,
    content: String
  ): WikiPage {
    checkUserHasPermission()
    wikiRepository.updateWikiPageContent(pageId, name, content)
    return fetchWikiPage(pageId)
  }

  @Transactional
  fun updateWikiPageName(
    pageId: Int,
    name: String
  ): WikiPage {
    checkUserHasPermission()
    wikiRepository.updateWikiPageName(pageId, name)
    return fetchWikiPage(pageId)
  }

  @Transactional
  fun updateWikiFolderName(
    folderId: Int,
    name: String
  ): WikiFolder {
    checkUserHasPermission()
    wikiRepository.updateWikiFolderName(folderId, name)
    return fetchFolder(folderId)
  }

  @Transactional
  fun createWiki(name: String): Wiki {
    checkUserHasPermission()
    val existingWiki = getWikiByName(name)
    if (existingWiki != null) {
      throw DuplicateEntityException("Wiki with name \"$name\" already exists")
    }
    val wikiId = wikiRepository.createWiki(name)
    val uuid = UUID.randomUUID().toString()
    wikiRepository.createRootFolder(uuid, wikiId)
    return fetchWiki(wikiId)
  }

  @Transactional
  fun createWikiFolder(wikiId: Int, folderName: String, parentFolderId: Int?): WikiFolder {
    checkUserHasPermission()
    val folderId = wikiRepository.createWikiFolder(wikiId, folderName, resolveFolderId(wikiId, parentFolderId))
    return fetchFolder(folderId)
  }

  @Transactional
  fun createWikiPage(wikiId: Int, pageName: String, parentFolderId: Int?): WikiPage {
    checkUserHasPermission()
    val pageId = wikiRepository.createWikiPage(wikiId, pageName, resolveFolderId(wikiId, parentFolderId))
    return fetchWikiPage(pageId)
  }

  @Transactional
  fun deleteFolder(folderId: Int) {
    checkUserHasPermission()
    val isRoot = getFolderById(folderId)?.isRoot
      ?: return
    if (isRoot) {
      error("Attempting to delete root folder $folderId")
    }
    wikiRepository.deleteFolderIfEmpty(folderId)
  }

  @Transactional
  fun deletePage(pageId: Int) {
    checkUserHasPermission()
    wikiRepository.deletePage(pageId)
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

  private fun fetchWiki(wikiId: Int): Wiki {
    return getWikiById(wikiId)
      ?: error("Wiki $wikiId not found")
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
