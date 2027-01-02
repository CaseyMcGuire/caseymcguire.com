package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AiConversation
import com.caseymcguiredotcom.codegen.graphql.types.DocumentPatch
import com.caseymcguiredotcom.codegen.graphql.types.ConfirmDocumentUploadFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.ConfirmDocumentUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.ConfirmDocumentUploadResponse
import com.caseymcguiredotcom.codegen.graphql.types.DeleteDocumentFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.DeleteDocumentInput
import com.caseymcguiredotcom.codegen.graphql.types.DeleteDocumentResponse
import com.caseymcguiredotcom.codegen.graphql.types.DocumentConnection
import com.caseymcguiredotcom.codegen.graphql.types.DocumentEdge
import com.caseymcguiredotcom.codegen.graphql.types.DocumentNotFoundResponse
import com.caseymcguiredotcom.codegen.graphql.types.DocumentResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDocumentResponse
import com.caseymcguiredotcom.codegen.graphql.types.FailedConfirmDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.FailedDeleteDocument
import com.caseymcguiredotcom.codegen.graphql.types.FailedStartDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.FailedUpdateDocument
import com.caseymcguiredotcom.codegen.graphql.types.PageInfo
import com.caseymcguiredotcom.codegen.graphql.types.StartDocumentUploadFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.StartDocumentUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.StartDocumentUploadResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulConfirmDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteDocument
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulStartDocumentUpload
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulUpdateDocument
import com.caseymcguiredotcom.codegen.graphql.types.UpdateDocumentFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.UpdateDocumentInput
import com.caseymcguiredotcom.codegen.graphql.types.UpdateDocumentResponse
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetFailureReason
import com.caseymcguiredotcom.ent.schema.AssetFileType
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.CursorService
import com.caseymcguiredotcom.services.aichat.AiChatService
import com.caseymcguiredotcom.services.library.AssetBeingIngestedException
import com.caseymcguiredotcom.services.library.AssetService
import com.caseymcguiredotcom.services.library.DocumentChange
import com.caseymcguiredotcom.services.library.DocumentService
import com.caseymcguiredotcom.services.library.ObjectStorageNotConfiguredException
import com.caseymcguiredotcom.services.library.getLoadedMetadata
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsData
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import org.slf4j.LoggerFactory
import tools.jackson.core.JacksonException
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.util.Locale
import java.util.UUID
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset
import com.caseymcguiredotcom.codegen.graphql.types.Document as GqlDocument
import com.caseymcguiredotcom.codegen.graphql.types.AssetFailureReason as GqlAssetFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.AssetFileType as GqlAssetFileType
import com.caseymcguiredotcom.codegen.graphql.types.AssetStatus as GqlAssetStatus

@DgsComponent
class DocumentDataFetcher(
  private val assetService: AssetService,
  private val documentService: DocumentService,
  private val objectMapper: ObjectMapper,
  private val globalIdCodec: GlobalIdCodec,
  private val cursorService: CursorService,
  private val aiChatService: AiChatService,
) {
  companion object {
    private const val DEFAULT_PAGE_SIZE = 20
    private const val MAX_PAGE_SIZE = 100
    private const val BYTES_PER_KILOBYTE = 1024L
    private const val BYTES_PER_MEGABYTE = 1024L * 1024
    private const val NOT_LOGGED_IN_MESSAGE = "You're not logged in. Please log in and try again."
    private const val ASSET_NOT_FOUND_MESSAGE = "That asset could not be found."
  }

  private val log = LoggerFactory.getLogger(DocumentDataFetcher::class.java)

  @DgsQuery(field = DgsConstants.QUERY.Documents)
  fun fetchDocuments(
    @InputArgument first: Int?,
    @InputArgument after: String?,
  ): DocumentConnection {
    val pageSize = first ?: DEFAULT_PAGE_SIZE
    require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }

    val afterAssetId = after?.let { cursorService.decode(it, AssetCursor::class.java).assetId }

    val fetchedAssets = documentService.fetchDocumentsOfCurrentUser(afterAssetId, limit = pageSize + 1)
    val edges = fetchedAssets.take(pageSize).map { toEdge(it) }

    return DocumentConnection(
      edges = edges,
      pageInfo = PageInfo(
        hasNextPage = fetchedAssets.size > pageSize,
        hasPreviousPage = false,
        startCursor = edges.firstOrNull()?.cursor,
        endCursor = edges.lastOrNull()?.cursor,
      ),
    )
  }

  @DgsQuery(field = DgsConstants.QUERY.Document)
  fun findDocument(@InputArgument id: String): DocumentResponse {
    val asset = globalIdCodec.decodeLongOrNull(id, GqlAsset::class)
      ?.let { documentService.findDocument(it) }
      ?: return DocumentNotFoundResponse(userFacingErrorMessage = ASSET_NOT_FOUND_MESSAGE)

    return SuccessfulDocumentResponse(document = toGqlDocument(asset))
  }

  @DgsData(parentType = DgsConstants.AICONVERSATION.TYPE_NAME, field = DgsConstants.AICONVERSATION.Documents)
  fun fetchDocumentsOfAiConversation(dfe: DgsDataFetchingEnvironment): List<GqlDocument> {
    val conversation = dfe.getSource<AiConversation>()
      ?: error("Missing parent AiConversation")

    return aiChatService.fetchDocumentsOfChat(UUID.fromString(conversation.id))
      .map { toGqlDocument(it) }
  }

  @DgsData(parentType = DgsConstants.DOCUMENT.TYPE_NAME, field = DgsConstants.DOCUMENT.HasSearchableText)
  fun checkForSearchableText(dfe: DgsDataFetchingEnvironment): Boolean? {
    val asset = dfe.getSource<GqlDocument>()
      ?: error("Missing parent Document")

    if (asset.status != GqlAssetStatus.INGESTED) {
      return null
    }

    val assetId = globalIdCodec.decodeLongOrNull(asset.id, GqlAsset::class)
      ?: error("Asset has an id that cannot be decoded: ${asset.id}")

    return documentService.hasSearchableText(assetId)
  }

  @DgsData(parentType = DgsConstants.DOCUMENT.TYPE_NAME, field = DgsConstants.DOCUMENT.ViewUrl)
  fun findViewUrl(dfe: DgsDataFetchingEnvironment): String? {
    val asset = dfe.getSource<GqlAsset>()
      ?: error("Missing parent Asset")

    val assetId = globalIdCodec.decodeLongOrNull(asset.id, GqlAsset::class)
      ?: error("Asset has an id that cannot be decoded: ${asset.id}")

    return assetService.findViewUrl(assetId)
  }

  @DgsMutation(field = DgsConstants.MUTATION.StartDocumentUpload)
  fun startDocumentUpload(@InputArgument input: StartDocumentUploadInput): StartDocumentUploadResponse {
    return try {
      val pendingUpload = documentService.startUpload(input.fileName)

      SuccessfulStartDocumentUpload(
        uploadUrl = pendingUpload.uploadUrl,
        documentEdge = toEdge(pendingUpload.asset),
      )
    } catch (e: Exception) {
      toFailedStartDocumentUpload(e)
    }
  }

  @DgsMutation(field = DgsConstants.MUTATION.ConfirmDocumentUpload)
  fun confirmDocumentUpload(@InputArgument input: ConfirmDocumentUploadInput): ConfirmDocumentUploadResponse {
    return try {
      val asset = documentService.confirmUpload(decodeAssetId(input.assetId))

      toConfirmResponse(asset)
    } catch (e: Exception) {
      toFailedConfirmDocumentUpload(e)
    }
  }

  @DgsMutation(field = DgsConstants.MUTATION.UpdateDocument)
  fun updateDocument(@InputArgument input: UpdateDocumentInput): UpdateDocumentResponse {
    return try {
      val asset = documentService.updateDocument(decodeAssetId(input.assetId), input.patches.map { toDocumentChange(it) })

      SuccessfulUpdateDocument(document = toGqlDocument(asset))
    } catch (e: Exception) {
      toFailedUpdateDocument(e)
    }
  }

  @DgsMutation(field = DgsConstants.MUTATION.DeleteDocument)
  fun deleteDocument(@InputArgument input: DeleteDocumentInput): DeleteDocumentResponse {
    return try {
      documentService.deleteDocument(decodeAssetId(input.assetId))

      SuccessfulDeleteDocument(deletedAssetId = input.assetId)
    } catch (e: Exception) {
      toFailedDeleteDocument(e)
    }
  }

  private fun toDocumentChange(patch: DocumentPatch): DocumentChange {
    val displayName = patch.setDisplayName
    val tableOfContents = patch.setTableOfContents

    return when {
      displayName != null -> DocumentChange.SetDisplayName(displayName)
      tableOfContents != null -> DocumentChange.SetTableOfContents(toTableOfContents(tableOfContents))
      else -> error("DocumentPatch names no change")
    }
  }

  private fun toTableOfContents(json: JsonNode): List<TableOfContentsEntry> {
    return try {
      objectMapper.treeToValue(json, object : TypeReference<List<TableOfContentsEntry>>() {})
    } catch (e: JacksonException) {
      log.warn("A table of contents could not be read from the submitted value", e)

      throw InvalidInputException("The table of contents is not in the expected form", "tableOfContents")
    }
  }

  private fun decodeAssetId(assetId: String): Long {
    return globalIdCodec.decodeLongOrNull(assetId, GqlAsset::class)
      ?: throw EntityNotFoundException("Asset not found")
  }

  private fun toConfirmResponse(asset: Asset): ConfirmDocumentUploadResponse {
    return when (asset.status) {
      AssetStatus.UPLOADED,
      AssetStatus.INGESTING,
      AssetStatus.INGESTED,
      AssetStatus.INGESTION_FAILED -> SuccessfulConfirmDocumentUpload(document = toGqlDocument(asset))
      AssetStatus.FAILED -> toFailedUpload(asset)
      AssetStatus.PENDING -> error("Asset ${asset.id} is still pending after its upload was confirmed")
    }
  }

  private fun toFailedUpload(asset: Asset): FailedConfirmDocumentUpload {
    val failureReason = asset.failureReason
      ?: error("Asset ${asset.id} failed without a failure reason")

    return when (failureReason) {
      AssetFailureReason.FILE_MISSING -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.FILE_MISSING,
        userFacingErrorMessage = "${asset.fileName} could not be uploaded: the file did not reach storage.",
        failedDocument = toGqlDocument(asset),
      )
      AssetFailureReason.NOT_A_PDF -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.NOT_A_PDF,
        userFacingErrorMessage = "${asset.fileName} could not be uploaded: only PDF files are accepted.",
        failedDocument = toGqlDocument(asset),
      )
      AssetFailureReason.TOO_LARGE -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.TOO_LARGE,
        userFacingErrorMessage = "${asset.fileName} could not be uploaded: " +
          "files can be at most ${formatFileSize(AssetService.MAX_FILE_SIZE_IN_BYTES)}.",
        failedDocument = toGqlDocument(asset),
      )
      AssetFailureReason.TIMED_OUT -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.TIMED_OUT,
        userFacingErrorMessage = "${asset.fileName} could not be uploaded: the upload was not finished in time.",
        failedDocument = toGqlDocument(asset),
      )
    }
  }

  private fun toFailedStartDocumentUpload(exception: Exception): FailedStartDocumentUpload {
    return when (exception) {
      is UserNotLoggedInException -> FailedStartDocumentUpload(
        reason = StartDocumentUploadFailureReason.NOT_AUTHENTICATED,
        userFacingErrorMessage = NOT_LOGGED_IN_MESSAGE,
      )
      is PermissionDeniedException -> FailedStartDocumentUpload(
        reason = StartDocumentUploadFailureReason.PERMISSION_DENIED,
        userFacingErrorMessage = "You don't have permission to upload files.",
      )
      is InvalidInputException -> FailedStartDocumentUpload(
        reason = StartDocumentUploadFailureReason.INVALID_FILE_NAME,
        userFacingErrorMessage = exception.input,
      )
      is ObjectStorageNotConfiguredException -> FailedStartDocumentUpload(
        reason = StartDocumentUploadFailureReason.STORAGE_NOT_CONFIGURED,
        userFacingErrorMessage = "File storage is not set up, so uploads are unavailable.",
      )
      else -> throw exception
    }
  }

  private fun toFailedConfirmDocumentUpload(exception: Exception): FailedConfirmDocumentUpload {
    return when (exception) {
      is UserNotLoggedInException -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.NOT_AUTHENTICATED,
        userFacingErrorMessage = NOT_LOGGED_IN_MESSAGE,
      )
      is EntityNotFoundException -> FailedConfirmDocumentUpload(
        reason = ConfirmDocumentUploadFailureReason.ASSET_NOT_FOUND,
        userFacingErrorMessage = ASSET_NOT_FOUND_MESSAGE,
      )
      else -> throw exception
    }
  }

  private fun toFailedUpdateDocument(exception: Exception): FailedUpdateDocument {
    return when (exception) {
      is UserNotLoggedInException -> FailedUpdateDocument(
        reason = UpdateDocumentFailureReason.NOT_AUTHENTICATED,
        userFacingErrorMessage = NOT_LOGGED_IN_MESSAGE,
      )
      is EntityNotFoundException -> FailedUpdateDocument(
        reason = UpdateDocumentFailureReason.ASSET_NOT_FOUND,
        userFacingErrorMessage = ASSET_NOT_FOUND_MESSAGE,
      )
      is InvalidInputException -> FailedUpdateDocument(
        reason = UpdateDocumentFailureReason.INVALID_INPUT,
        invalidField = exception.field,
        userFacingErrorMessage = exception.input,
      )
      else -> throw exception
    }
  }

  private fun toFailedDeleteDocument(exception: Exception): FailedDeleteDocument {
    return when (exception) {
      is UserNotLoggedInException -> FailedDeleteDocument(
        reason = DeleteDocumentFailureReason.NOT_AUTHENTICATED,
        userFacingErrorMessage = NOT_LOGGED_IN_MESSAGE,
      )
      is EntityNotFoundException -> FailedDeleteDocument(
        reason = DeleteDocumentFailureReason.ASSET_NOT_FOUND,
        userFacingErrorMessage = ASSET_NOT_FOUND_MESSAGE,
      )
      is AssetBeingIngestedException -> FailedDeleteDocument(
        reason = DeleteDocumentFailureReason.BEING_INGESTED,
        userFacingErrorMessage = "This file is still being processed. Try again in a moment.",
      )
      else -> throw exception
    }
  }

  private fun toEdge(asset: Asset): DocumentEdge {
    return DocumentEdge(
      node = toGqlDocument(asset),
      cursor = cursorService.encode(AssetCursor(assetId = asset.id)),
    )
  }

  private fun toGqlDocument(asset: Asset): GqlDocument {
    return GqlDocument(
      id = globalIdCodec.encode(GqlAsset::class, asset.id),
      displayName = asset.getLoadedMetadata().displayName,
      fileName = asset.fileName,
      fileType = asset.fileType?.let { toGqlFileType(it) },
      sizeInBytes = asset.sizeInBytes?.toDouble(),
      formattedSize = asset.sizeInBytes?.let { formatFileSize(it) },
      status = toGqlStatus(asset.status),
      failureReason = asset.failureReason?.let { toGqlFailureReason(it) },
      createdAt = asset.createdAt.toString(),
      tableOfContents = objectMapper.valueToTree(asset.getLoadedMetadata().tableOfContents.orEmpty()),
    )
  }

  private fun formatFileSize(sizeInBytes: Long): String {
    if (sizeInBytes < BYTES_PER_KILOBYTE) {
      return "$sizeInBytes B"
    }

    if (sizeInBytes < BYTES_PER_MEGABYTE) {
      return String.format(Locale.ROOT, "%.1f KB", sizeInBytes.toDouble() / BYTES_PER_KILOBYTE)
    }

    return String.format(Locale.ROOT, "%.1f MB", sizeInBytes.toDouble() / BYTES_PER_MEGABYTE)
  }

  private fun toGqlStatus(status: AssetStatus): GqlAssetStatus {
    return when (status) {
      AssetStatus.PENDING -> GqlAssetStatus.PENDING
      AssetStatus.UPLOADED -> GqlAssetStatus.UPLOADED
      AssetStatus.FAILED -> GqlAssetStatus.FAILED
      AssetStatus.INGESTING -> GqlAssetStatus.INGESTING
      AssetStatus.INGESTED -> GqlAssetStatus.INGESTED
      AssetStatus.INGESTION_FAILED -> GqlAssetStatus.INGESTION_FAILED
    }
  }

  private fun toGqlFailureReason(failureReason: AssetFailureReason): GqlAssetFailureReason {
    return when (failureReason) {
      AssetFailureReason.FILE_MISSING -> GqlAssetFailureReason.FILE_MISSING
      AssetFailureReason.NOT_A_PDF -> GqlAssetFailureReason.NOT_A_PDF
      AssetFailureReason.TOO_LARGE -> GqlAssetFailureReason.TOO_LARGE
      AssetFailureReason.TIMED_OUT -> GqlAssetFailureReason.TIMED_OUT
    }
  }

  private fun toGqlFileType(fileType: AssetFileType): GqlAssetFileType {
    return when (fileType) {
      AssetFileType.PDF -> GqlAssetFileType.PDF
    }
  }

  data class AssetCursor(
    val assetId: Long,
  )
}
