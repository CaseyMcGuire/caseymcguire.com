package com.caseymcguiredotcom.services

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.db.models.wiki.WikiNode
import com.caseymcguiredotcom.db.models.wiki.WikiNodeFolder
import com.caseymcguiredotcom.db.models.wiki.WikiNodePage
import com.caseymcguiredotcom.db.models.wiki.WikiNodeType
import com.caseymcguiredotcom.db.models.wiki.WikiTreeFolder
import com.caseymcguiredotcom.db.models.wiki.WikiTreeNode
import com.caseymcguiredotcom.db.models.wiki.WikiTreePage
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.EntClientScope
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
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.TransactionResult
import entkt.runtime.result.TransactionScope
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class WikiService(
  private val entClient: EntClient,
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
    name: String?,
    content: String?
  ): WikiPage {
    return entClient.wikiPages
      .update(pageId) {
        if (name != null) {
          this.name = name
        }
        if (content != null) {
          this.content = content
        }
        this.updatedAt = time.now().toInstant()
      }
      .saveAndLoad(sessionService.getViewerContext())
      .getOrThrowAppException()
  }

  fun replaceTextInWikiPage(pageId: Int, oldText: String, newText: String): WikiPage {
    val viewerContext = sessionService.getViewerContext()

    return entClient
      .withTransaction { tx ->
        val page = lockPage(tx, pageId, viewerContext)
          ?: throw EntityNotFoundException("Page $pageId not found")

        requireTextOccursOnce(page.content, oldText)

        tx.wikiPages
          .update(pageId) {
            this.content = page.content.replace(oldText, newText)
            this.updatedAt = time.now().toInstant()
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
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

  fun createWikiPage(wikiId: Int, pageName: String, parentFolderId: Int?, content: String = ""): WikiPage {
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
            content = content,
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

  fun moveFolder(
    wikiId: Int,
    folderId: Int,
    destinationFolderId: Int,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?
  ): WikiFolder {
    val viewerContext = sessionService.getViewerContext()

    return entClient
      .withTransaction { tx ->
        lockRootFolder(tx, wikiId, viewerContext)
        requireFolderInWiki(tx, wikiId, folderId, viewerContext)
        lockFolder(tx, destinationFolderId, viewerContext)
          ?: throw EntityNotFoundException("Folder $destinationFolderId not found")

        val displayOrder = findOrMakeDisplayOrderBetween(
          tx = tx,
          folderId = destinationFolderId,
          beforeSiblingId = beforeSiblingId,
          afterSiblingId = afterSiblingId,
          viewerContext = viewerContext,
        )

        tx.wikiFolders
          .update(folderId) {
            this.parentFolderId = destinationFolderId
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  fun movePage(
    wikiId: Int,
    pageId: Int,
    destinationFolderId: Int,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?
  ): WikiPage {
    val viewerContext = sessionService.getViewerContext()

    return entClient
      .withTransaction { tx ->
        requirePageInWiki(tx, wikiId, pageId, viewerContext)
        lockFolder(tx, destinationFolderId, viewerContext)
          ?: throw EntityNotFoundException("Folder $destinationFolderId not found")

        val displayOrder = findOrMakeDisplayOrderBetween(
          tx = tx,
          folderId = destinationFolderId,
          beforeSiblingId = beforeSiblingId,
          afterSiblingId = afterSiblingId,
          viewerContext = viewerContext,
        )

        tx.wikiPages
          .update(pageId) {
            this.parentFolderId = destinationFolderId
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  // A null destinationFolderId means the top level of the folder's wiki, and a null position means
  // after the last item. The position counts the destination's items without the folder itself.
  fun moveFolderToPosition(folderId: Int, destinationFolderId: Int?, position: Int?): WikiFolder {
    val viewerContext = sessionService.getViewerContext()

    return entClient
      .withTransaction { tx ->
        val folder = tx.wikiFolders
          .findById(viewerContext, folderId)
          .orRollback()
          ?: throw EntityNotFoundException("Folder $folderId not found")
        lockRootFolder(tx, folder.wikiId, viewerContext)
        val destinationFolder = lockDestinationFolder(tx, folder.wikiId, destinationFolderId, viewerContext)

        val displayOrder = findOrMakeDisplayOrderAtPosition(
          tx = tx,
          folderId = destinationFolder.id,
          movedNodeId = WikiGlobalId(WikiNodeType.FOLDER, folderId),
          position = position,
          viewerContext = viewerContext,
        )

        tx.wikiFolders
          .update(folderId) {
            this.parentFolderId = destinationFolder.id
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  // A null destinationFolderId means the top level of the page's wiki, and a null position means
  // after the last item. The position counts the destination's items without the page itself.
  fun movePageToPosition(pageId: Int, destinationFolderId: Int?, position: Int?): WikiPage {
    val viewerContext = sessionService.getViewerContext()

    return entClient
      .withTransaction { tx ->
        val page = tx.wikiPages
          .findById(viewerContext, pageId)
          .orRollback()
          ?: throw EntityNotFoundException("Page $pageId not found")
        val destinationFolder = lockDestinationFolder(tx, page.wikiId, destinationFolderId, viewerContext)

        val displayOrder = findOrMakeDisplayOrderAtPosition(
          tx = tx,
          folderId = destinationFolder.id,
          movedNodeId = WikiGlobalId(WikiNodeType.PAGE, pageId),
          position = position,
          viewerContext = viewerContext,
        )

        tx.wikiPages
          .update(pageId) {
            this.parentFolderId = destinationFolder.id
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
      .getOrThrowAppException()
  }

  fun getChildrenOfParentFolders(folderIds: Set<Int>): Map<Int, List<WikiNode>> {
    return fetchChildrenByFolderId(entClient, folderIds, sessionService.getViewerContext())
  }

  fun getFolderById(folderId: Int): WikiFolder? {
    return entClient.wikiFolders
      .findById(sessionService.getViewerContext(), folderId)
      .getOrThrow()
  }

  fun getChildrenOfRootFolder(wikiId: Int): List<WikiNode> {
    val rootFolder = getRootFolderByWikiId(wikiId) ?:
      error("No root folder found for wiki $wikiId")
    return fetchChildren(entClient, rootFolder.id, sessionService.getViewerContext())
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

  fun getWikiTree(wikiId: Int): List<WikiTreeNode> {
    val viewerContext = sessionService.getViewerContext()
    val folders = fetchFoldersOfWiki(wikiId, viewerContext)
    val pages = fetchPagesOfWiki(wikiId, viewerContext)

    val rootFolder = folders.firstOrNull { it.isRoot }
      ?: error("No root folder found for wiki $wikiId")

    requireEveryParentFolderLoaded(wikiId, folders, pages)

    val nodesByParentFolderId = groupNodesByParentFolderId(folders, pages)

    return buildTreeNodes(rootFolder.id, nodesByParentFolderId)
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

  private fun fetchFoldersOfWiki(wikiId: Int, viewerContext: ViewerContext<AppViewer>): List<WikiFolder> {
    return entClient.wikiFolders
      .query {
        where(WikiFolder.wikiId eq wikiId)
        orderBy(WikiFolder.id.asc())
      }
      .all(viewerContext)
      .getOrThrow()
  }

  private fun fetchPagesOfWiki(wikiId: Int, viewerContext: ViewerContext<AppViewer>): List<WikiPage> {
    return entClient.wikiPages
      .query {
        where(WikiPage.wikiId eq wikiId)
        orderBy(WikiPage.id.asc())
      }
      .all(viewerContext)
      .getOrThrow()
  }

  private fun requireEveryParentFolderLoaded(wikiId: Int, folders: List<WikiFolder>, pages: List<WikiPage>) {
    val folderIds = folders.map { it.id }.toSet()

    for (folder in folders) {
      if (folder.isRoot) {
        continue
      }

      val parentFolderId = checkNotNull(folder.parentFolderId) {
        "Folder ${folder.id} is not a root folder but has no parent folder"
      }

      check(parentFolderId in folderIds) {
        "Folder ${folder.id} is in folder $parentFolderId, which was not loaded with wiki $wikiId"
      }
    }

    for (page in pages) {
      check(page.parentFolderId in folderIds) {
        "Page ${page.id} is in folder ${page.parentFolderId}, which was not loaded with wiki $wikiId"
      }
    }
  }

  private fun groupNodesByParentFolderId(
    folders: List<WikiFolder>,
    pages: List<WikiPage>,
  ): Map<Int, List<WikiNode>> {
    val nodesByParentFolderId = mutableMapOf<Int, MutableList<WikiNode>>()

    for (folder in folders) {
      if (folder.isRoot) {
        continue
      }

      val parentFolderId = checkNotNull(folder.parentFolderId) {
        "Folder ${folder.id} is not a root folder but has no parent folder"
      }

      nodesByParentFolderId.getOrPut(parentFolderId) { mutableListOf() }.add(folder.toWikiNode())
    }

    for (page in pages) {
      nodesByParentFolderId.getOrPut(page.parentFolderId) { mutableListOf() }.add(page.toWikiNode())
    }

    for (nodes in nodesByParentFolderId.values) {
      nodes.sortBy { it.displayOrder }
    }

    return nodesByParentFolderId
  }

  private fun buildTreeNodes(
    folderId: Int,
    nodesByParentFolderId: Map<Int, List<WikiNode>>,
  ): List<WikiTreeNode> {
    return nodesByParentFolderId[folderId].orEmpty().map { node ->
      when (node) {
        is WikiNodeFolder -> WikiTreeFolder(
          folder = node.folder,
          children = buildTreeNodes(node.id, nodesByParentFolderId),
        )

        is WikiNodePage -> WikiTreePage(node.page)
      }
    }
  }

  private fun fetchChildren(
    client: EntClientScope,
    folderId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): List<WikiNode> {
    return fetchChildrenByFolderId(client, setOf(folderId), viewerContext).getValue(folderId)
  }

  private fun fetchChildrenByFolderId(
    client: EntClientScope,
    folderIds: Set<Int>,
    viewerContext: ViewerContext<AppViewer>,
  ): Map<Int, List<WikiNode>> {
    val foldersByParentId = fetchChildFolders(client, folderIds, viewerContext).groupBy { it.parentFolderId }
    val pagesByParentId = fetchChildPages(client, folderIds, viewerContext).groupBy { it.parentFolderId }

    return folderIds.associateWith { folderId ->
      val folderNodes = foldersByParentId[folderId].orEmpty().map { it.toWikiNode() }
      val pageNodes = pagesByParentId[folderId].orEmpty().map { it.toWikiNode() }

      (folderNodes + pageNodes).sortedBy { it.displayOrder }
    }
  }

  private fun fetchChildFolders(
    client: EntClientScope,
    parentFolderIds: Set<Int>,
    viewerContext: ViewerContext<AppViewer>,
  ): List<WikiFolder> {
    return client.wikiFolders
      .query {
        where(WikiFolder.parentFolderId `in` parentFolderIds)
        orderBy(WikiFolder.id.asc())
      }
      .all(viewerContext)
      .getOrThrow()
  }

  private fun fetchChildPages(
    client: EntClientScope,
    parentFolderIds: Set<Int>,
    viewerContext: ViewerContext<AppViewer>,
  ): List<WikiPage> {
    return client.wikiPages
      .query {
        where(WikiPage.parentFolderId `in` parentFolderIds)
        orderBy(WikiPage.id.asc())
      }
      .all(viewerContext)
      .getOrThrow()
  }

  private fun TransactionScope.findOrMakeDisplayOrderBetween(
    tx: EntTransactionClient,
    folderId: Int,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?,
    viewerContext: ViewerContext<AppViewer>,
  ): String {
    val siblings = fetchChildren(tx, folderId, viewerContext)

    // Null means the two siblings' display orders leave no room between them.
    val displayOrder = findDisplayOrderBetween(siblings, beforeSiblingId, afterSiblingId)

    if (displayOrder != null) {
      return displayOrder
    }

    val renumberedSiblings = renumberChildren(tx, folderId, siblings, viewerContext)

    return findDisplayOrderBetween(renumberedSiblings, beforeSiblingId, afterSiblingId)
      ?: error("No room between siblings of folder $folderId after renumbering")
  }

  private fun findDisplayOrderBetween(
    siblings: List<WikiNode>,
    beforeSiblingId: WikiGlobalId?,
    afterSiblingId: WikiGlobalId?,
  ): String? {
    val beforeSibling = beforeSiblingId?.let { siblingId ->
      findSibling(siblings, siblingId)
        ?: error("No node found for before sibling: $siblingId")
    }

    val afterSibling = afterSiblingId?.let { siblingId ->
      findSibling(siblings, siblingId)
        ?: error("No node found for after sibling: $siblingId")
    }

    if (beforeSibling != null && afterSibling != null && beforeSibling.index + 1 != afterSibling.index) {
      error("Nodes aren't siblings. beforeResult: $beforeSibling afterResult: $afterSibling")
    }

    return LexoRank.calculateMiddle(
      beforeSibling?.value?.displayOrder,
      afterSibling?.value?.displayOrder,
    )
  }

  private fun TransactionScope.renumberChildren(
    tx: EntTransactionClient,
    folderId: Int,
    children: List<WikiNode>,
    viewerContext: ViewerContext<AppViewer>,
  ): List<WikiNode> {
    val displayOrders = LexoRank.generateRanks(children.size)

    children.zip(displayOrders).forEach { (child, displayOrder) ->
      when (child) {
        is WikiNodeFolder -> tx.wikiFolders
          .update(child.id) {
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()

        is WikiNodePage -> tx.wikiPages
          .update(child.id) {
            this.displayOrder = displayOrder
          }
          .saveAndLoad(viewerContext)
          .orRollback()
      }
    }

    return fetchChildren(tx, folderId, viewerContext)
  }

  private fun findSibling(siblings: List<WikiNode>, siblingId: WikiGlobalId): IndexedValue<WikiNode>? {
    return siblings.withIndex().find { it.value.id == siblingId.id && it.value.type == siblingId.type }
  }

  private fun TransactionScope.findOrMakeDisplayOrderAtPosition(
    tx: EntTransactionClient,
    folderId: Int,
    movedNodeId: WikiGlobalId,
    position: Int?,
    viewerContext: ViewerContext<AppViewer>,
  ): String {
    // The moved node is left out so that a position means the same thing
    // whether or not the node is already in the folder.
    val otherChildren = fetchChildren(tx, folderId, viewerContext).without(movedNodeId)
    val resolvedPosition = resolvePosition(position, otherChildren.size)

    // Null means the display orders on either side of the position leave no room between them.
    val displayOrder = findDisplayOrderAtPosition(otherChildren, resolvedPosition)

    if (displayOrder != null) {
      return displayOrder
    }

    val renumberedChildren = renumberChildren(tx, folderId, otherChildren, viewerContext).without(movedNodeId)

    return findDisplayOrderAtPosition(renumberedChildren, resolvedPosition)
      ?: error("No room at position $resolvedPosition of folder $folderId after renumbering")
  }

  private fun resolvePosition(position: Int?, otherChildCount: Int): Int {
    if (position == null) {
      return otherChildCount
    }

    if (position < 0 || position > otherChildCount) {
      throw InvalidInputException("Position $position is out of range; it must be from 0 to $otherChildCount")
    }

    return position
  }

  private fun findDisplayOrderAtPosition(otherChildren: List<WikiNode>, position: Int): String? {
    val previousChild = otherChildren.getOrNull(position - 1)
    val nextChild = otherChildren.getOrNull(position)

    return LexoRank.calculateMiddle(previousChild?.displayOrder, nextChild?.displayOrder)
  }

  private fun List<WikiNode>.without(nodeId: WikiGlobalId): List<WikiNode> {
    return filterNot { it.id == nodeId.id && it.type == nodeId.type }
  }

  private fun TransactionScope.lockDestinationFolder(
    tx: EntTransactionClient,
    wikiId: Int,
    destinationFolderId: Int?,
    viewerContext: ViewerContext<AppViewer>,
  ): WikiFolder {
    if (destinationFolderId == null) {
      return lockRootFolder(tx, wikiId, viewerContext)
        ?: error("Integrity Error: Wiki $wikiId has no root folder")
    }

    val destinationFolder = lockFolder(tx, destinationFolderId, viewerContext)
      ?: throw EntityNotFoundException("Folder $destinationFolderId not found")

    if (destinationFolder.wikiId != wikiId) {
      throw InvalidInputException("Folder $destinationFolderId does not belong to wiki $wikiId")
    }

    return destinationFolder
  }

  private fun TransactionScope.lockRootFolder(
    tx: EntTransactionClient,
    wikiId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): WikiFolder? {
    return tx.wikiFolders
      .query {
        where(WikiFolder.wikiId eq wikiId)
        where(WikiFolder.isRoot eq true)
      }
      .forUpdate()
      .firstOrNull(viewerContext)
      .orRollback()
  }

  private fun TransactionScope.requireFolderInWiki(
    tx: EntTransactionClient,
    wikiId: Int,
    folderId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ) {
    val folder = tx.wikiFolders
      .findById(viewerContext, folderId)
      .orRollback()

    if (folder?.wikiId != wikiId) {
      throw EntityNotFoundException("Folder $folderId not found for wiki $wikiId")
    }
  }

  private fun TransactionScope.requirePageInWiki(
    tx: EntTransactionClient,
    wikiId: Int,
    pageId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ) {
    val page = tx.wikiPages
      .findById(viewerContext, pageId)
      .orRollback()

    if (page?.wikiId != wikiId) {
      error("No page with ID: $pageId")
    }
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

  private fun TransactionScope.lockPage(
    tx: EntTransactionClient,
    pageId: Int,
    viewerContext: ViewerContext<AppViewer>,
  ): WikiPage? {
    return tx.wikiPages
      .query {
        where(WikiPage.id eq pageId)
      }
      .forUpdate()
      .firstOrNull(viewerContext)
      .orRollback()
  }

  private fun requireTextOccursOnce(content: String, text: String) {
    if (text.isEmpty()) {
      throw InvalidInputException("The text to replace cannot be empty")
    }

    val occurrences = countOccurrencesAtEveryPosition(content, text)

    if (occurrences == 0) {
      throw InvalidInputException("The text to replace was not found in the page")
    }
    if (occurrences > 1) {
      throw InvalidInputException("The text to replace occurs $occurrences times in the page; it must occur exactly once")
    }
  }

  private fun countOccurrencesAtEveryPosition(content: String, text: String): Int {
    var occurrences = 0
    var position = content.indexOf(text)

    while (position >= 0) {
      occurrences++
      position = content.indexOf(text, position + 1)
    }

    return occurrences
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

  private fun resolveFolderId(wikiId: Int, providedFolderId: Int?): Int {
    return if (providedFolderId != null) {
      providedFolderId
    } else {
      getRootFolderByWikiId(wikiId)?.id
        ?: error("Integrity Error: Wiki $wikiId has no root folder")
    }
  }
}
