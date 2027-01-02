package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.schema.AssetFileType
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.SessionService
import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.TransactionResult
import entkt.runtime.result.deniedAsNull
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Service

/**
 * A document is an asset that has document metadata. Every asset this service returns has its
 * metadata loaded, so getLoadedMetadata can be called on it.
 */
@Service
class DocumentService(
  private val entClient: EntClient,
  private val sessionService: SessionService,
  private val assetService: AssetService,
) {
  fun startUpload(fileName: String): PendingAssetUpload {
    val viewerContext = sessionService.getViewerContext()

    val asset = entClient
      .withTransaction { tx ->
        val asset = assetService
          .createPendingAsset(tx, fileName)
          .orRollback()

        tx.documentMetadata
          .create(
            displayName = fileName,
            assetId = asset.id,
          )
          .save(viewerContext)
          .orRollback()

        asset
      }
      .getOrThrowAppException()

    return PendingAssetUpload(fetchDocument(asset.id), assetService.buildUploadUrl(asset))
  }

  fun confirmUpload(assetId: Long): Asset {
    findDocument(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    val asset = assetService.confirmUpload(assetId, acceptedFileType = AssetFileType.PDF)

    return fetchDocument(asset.id)
  }

  fun fetchDocumentsOfCurrentUser(afterAssetId: Long?, limit: Int): List<Asset> {
    val userId = getLoggedInUserId()

    return entClient.assets
      .query {
        where(Asset.userId eq userId)
        // Only assets that are documents: those with a metadata row.
        where(Asset.metadata.exists())
        if (afterAssetId != null) {
          where(Asset.id lt afterAssetId)
        }
        orderBy(Asset.id.desc())
        limit(limit)
        loadMetadata()
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun fetchDocumentsOfAllUsers(afterAssetId: Long?, limit: Int): List<Asset> {
    return entClient.assets
      .query {
        // Only assets that are documents: those with a metadata row.
        where(Asset.metadata.exists())
        if (afterAssetId != null) {
          where(Asset.id lt afterAssetId)
        }
        orderBy(Asset.id.desc())
        limit(limit)
        loadMetadata()
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun findDocument(assetId: Long): Asset? {
    return entClient.assets
      .query {
        where(Asset.id eq assetId)
        // Only assets that are documents: those with a metadata row.
        where(Asset.metadata.exists())
        loadMetadata()
      }
      .firstOrNull(sessionService.getViewerContext())
      .visibleOrNull()
      .getOrThrow()
  }

  /** The documents among the given assets that the viewer can load, in no particular order. */
  fun fetchDocumentsByIds(assetIds: List<Long>): List<Asset> {
    return entClient.assets
      .query {
        where(Asset.id `in` assetIds)
        // Only assets that are documents: those with a metadata row.
        where(Asset.metadata.exists())
        loadMetadata()
      }
      .all(sessionService.getViewerContext())
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()
  }

  fun updateDocument(assetId: Long, changes: List<DocumentChange>): Asset {
    getLoggedInUserId()
    val document = findDocument(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    requireEachFieldChangedOnce(changes)

    if (changes.isEmpty()) {
      return document
    }

    entClient.documentMetadata
      .update(document.getLoadedMetadata().id) {
        for (change in changes) {
          when (change) {
            is DocumentChange.SetDisplayName -> displayName = change.displayName.trim()
            is DocumentChange.SetTableOfContents -> tableOfContents = change.tableOfContents.map { trimTitles(it) }
          }
        }
      }
      .save(sessionService.getViewerContext())
      .getOrThrowAppException()

    return fetchDocument(document.id)
  }

  fun deleteDocument(assetId: Long) {
    getLoggedInUserId()
    findDocument(assetId)
      ?: throw EntityNotFoundException("Asset not found")

    assetService.deleteAsset(assetId)
  }

  fun fetchChunksFromPosition(assetId: Long, fromPosition: Int, toPage: Int?, limit: Int): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        where(AssetChunk.position gte fromPosition)
        if (toPage != null) {
          where(AssetChunk.pageNumber lte toPage)
        }
        orderBy(AssetChunk.position.asc())
        limit(limit)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun fetchAllChunks(assetId: Long): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        orderBy(AssetChunk.position.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  fun fetchChunksFromPage(assetId: Long, fromPage: Int, toPage: Int?, limit: Int): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        where(AssetChunk.pageNumber gte fromPage)
        if (toPage != null) {
          where(AssetChunk.pageNumber lte toPage)
        }
        orderBy(AssetChunk.position.asc())
        limit(limit)
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
  }

  /** Loads every chunk of the asset and matches in Kotlin, because entkt can only match text with its case. */
  fun fetchChunksContaining(assetId: Long, text: String): List<AssetChunk> {
    return entClient.assetChunks.indexes
      .assetId(assetId)
      .query {
        orderBy(AssetChunk.position.asc())
      }
      .all(sessionService.getViewerContext())
      .getOrThrow()
      .filter { it.content.contains(text, ignoreCase = true) }
  }

  /** Loads a chunk only to learn that one exists, because entkt has no existence query yet. */
  fun hasSearchableText(assetId: Long): Boolean {
    val anyChunk = entClient.assetChunks
      .query {
        where(AssetChunk.assetId eq assetId)
        limit(1)
      }
      .firstOrNull(sessionService.getViewerContext())
      .getOrThrow()

    return anyChunk != null
  }

  private fun fetchDocument(assetId: Long): Asset {
    return findDocument(assetId)
      ?: error("Document $assetId cannot be loaded by the viewer who just changed it")
  }

  private fun trimTitles(entry: TableOfContentsEntry): TableOfContentsEntry {
    return entry.copy(
      title = entry.title.trim(),
      children = entry.children.map { trimTitles(it) },
    )
  }

  private fun requireEachFieldChangedOnce(changes: List<DocumentChange>) {
    val hasTwoChangesToOneField = changes.groupBy { it::class }.any { it.value.size > 1 }

    if (hasTwoChangesToOneField) {
      throw InvalidInputException("A field can be changed only once in a save")
    }
  }

  private fun getLoggedInUserId(): Int {
    return sessionService.getLoggedInUserId()
      ?: throw UserNotLoggedInException()
  }

  private fun <T> MutationResult<T>.getOrThrowAppException(): T {
    if (this is MutationResult.Failed) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun <T> TransactionResult<T>.getOrThrowAppException(): T {
    if (this is TransactionResult.Failed) {
      throw toAppException(exception)
    }
    return getOrThrow()
  }

  private fun toAppException(exception: Exception): Exception {
    return when (exception) {
      is EntMutationPrivacyDeniedException -> PermissionDeniedException("Admin access required")
      is EntValidationException -> exception.violations.first().let { InvalidInputException(it.message, it.field) }
      else -> exception
    }
  }
}
