package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.AssetConnection
import com.caseymcguiredotcom.codegen.graphql.types.AssetEdge
import com.caseymcguiredotcom.codegen.graphql.types.AssetErrorCode
import com.caseymcguiredotcom.codegen.graphql.types.CompleteAssetUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.CompleteAssetUploadResponse
import com.caseymcguiredotcom.codegen.graphql.types.DeleteAssetInput
import com.caseymcguiredotcom.codegen.graphql.types.DeleteAssetResponse
import com.caseymcguiredotcom.codegen.graphql.types.FailedAssetResponse
import com.caseymcguiredotcom.codegen.graphql.types.PageInfo
import com.caseymcguiredotcom.codegen.graphql.types.StartAssetUploadInput
import com.caseymcguiredotcom.codegen.graphql.types.StartAssetUploadResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCompleteAssetUpload
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteAsset
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulStartAssetUpload
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetFileType
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.CursorService
import com.caseymcguiredotcom.services.library.AssetService
import com.caseymcguiredotcom.services.library.ObjectStorageNotConfiguredException
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import org.slf4j.LoggerFactory
import java.util.Locale
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset
import com.caseymcguiredotcom.codegen.graphql.types.AssetFileType as GqlAssetFileType
import com.caseymcguiredotcom.codegen.graphql.types.AssetStatus as GqlAssetStatus

@DgsComponent
class AssetDataFetcher(
  private val assetService: AssetService,
  private val globalIdCodec: GlobalIdCodec,
  private val cursorService: CursorService,
) {
  companion object {
    private const val DEFAULT_PAGE_SIZE = 20
    private const val MAX_PAGE_SIZE = 100
    private const val BYTES_PER_KILOBYTE = 1024L
    private const val BYTES_PER_MEGABYTE = 1024L * 1024
  }

  private val log = LoggerFactory.getLogger(AssetDataFetcher::class.java)

  @DgsQuery(field = DgsConstants.QUERY.Assets)
  fun fetchAssets(
    @InputArgument first: Int?,
    @InputArgument after: String?,
  ): AssetConnection {
    val pageSize = first ?: DEFAULT_PAGE_SIZE
    require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }

    val afterAssetId = after?.let { cursorService.decode(it, AssetCursor::class.java).assetId }

    val fetchedAssets = assetService.fetchAssetsOfCurrentUser(afterAssetId, limit = pageSize + 1)
    val edges = fetchedAssets.take(pageSize).map { toEdge(it) }

    return AssetConnection(
      edges = edges,
      pageInfo = PageInfo(
        hasNextPage = fetchedAssets.size > pageSize,
        hasPreviousPage = false,
        startCursor = edges.firstOrNull()?.cursor,
        endCursor = edges.lastOrNull()?.cursor,
      ),
    )
  }

  @DgsQuery(field = DgsConstants.QUERY.Asset)
  fun findAsset(@InputArgument id: String): GqlAsset? {
    val assetId = globalIdCodec.decodeLongOrNull(id, GqlAsset::class)
      ?: return null

    return assetService.findAsset(assetId)?.let { toGqlAsset(it) }
  }

  @DgsMutation(field = DgsConstants.MUTATION.StartAssetUpload)
  fun startAssetUpload(@InputArgument input: StartAssetUploadInput): StartAssetUploadResponse {
    return try {
      val pendingUpload = assetService.createPendingUpload(input.fileName)

      SuccessfulStartAssetUpload(
        uploadUrl = pendingUpload.uploadUrl,
        assetEdge = toEdge(pendingUpload.asset),
      )
    } catch (e: Exception) {
      toFailedResponse(e)
    }
  }

  @DgsMutation(field = DgsConstants.MUTATION.CompleteAssetUpload)
  fun completeAssetUpload(@InputArgument input: CompleteAssetUploadInput): CompleteAssetUploadResponse {
    return try {
      val asset = assetService.completeUpload(decodeAssetId(input.assetId))

      SuccessfulCompleteAssetUpload(asset = toGqlAsset(asset))
    } catch (e: Exception) {
      toFailedResponse(e)
    }
  }

  @DgsMutation(field = DgsConstants.MUTATION.DeleteAsset)
  fun deleteAsset(@InputArgument input: DeleteAssetInput): DeleteAssetResponse {
    return try {
      assetService.deleteAsset(decodeAssetId(input.assetId))

      SuccessfulDeleteAsset(deletedAssetId = input.assetId)
    } catch (e: Exception) {
      toFailedResponse(e)
    }
  }

  private fun decodeAssetId(assetId: String): Long {
    return globalIdCodec.decodeLongOrNull(assetId, GqlAsset::class)
      ?: throw EntityNotFoundException("Asset not found")
  }

  private fun toEdge(asset: Asset): AssetEdge {
    return AssetEdge(
      node = toGqlAsset(asset),
      cursor = cursorService.encode(AssetCursor(assetId = asset.id)),
    )
  }

  private fun toGqlAsset(asset: Asset): GqlAsset {
    return GqlAsset(
      id = globalIdCodec.encode(GqlAsset::class, asset.id),
      displayName = asset.displayName,
      fileType = asset.fileType?.let { toGqlFileType(it) },
      sizeInBytes = asset.sizeInBytes?.toDouble(),
      formattedSize = asset.sizeInBytes?.let { formatFileSize(it) },
      status = toGqlStatus(asset.status),
      createdAt = asset.createdAt.toString(),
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
    }
  }

  private fun toGqlFileType(fileType: AssetFileType): GqlAssetFileType {
    return when (fileType) {
      AssetFileType.PDF -> GqlAssetFileType.PDF
    }
  }

  private fun toFailedResponse(exception: Exception): FailedAssetResponse {
    return when (exception) {
      is UserNotLoggedInException -> FailedAssetResponse(
        errorCode = AssetErrorCode.NOT_AUTHENTICATED,
        userFacingErrorMessage = "You're not logged in. Please log in and try again.",
      )
      is PermissionDeniedException -> FailedAssetResponse(
        errorCode = AssetErrorCode.PERMISSION_DENIED,
        userFacingErrorMessage = "You don't have permission to do that.",
      )
      is EntityNotFoundException -> FailedAssetResponse(
        errorCode = AssetErrorCode.ASSET_NOT_FOUND,
        userFacingErrorMessage = "That asset could not be found.",
      )
      is InvalidInputException -> FailedAssetResponse(
        errorCode = AssetErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = exception.input,
      )
      is ObjectStorageNotConfiguredException -> FailedAssetResponse(
        errorCode = AssetErrorCode.STORAGE_NOT_CONFIGURED,
        userFacingErrorMessage = "File storage is not set up, so uploads are unavailable.",
      )
      else -> {
        log.error("An asset request failed", exception)

        FailedAssetResponse(
          errorCode = AssetErrorCode.UNKNOWN,
          userFacingErrorMessage = "Something went wrong. Please try again.",
        )
      }
    }
  }

  data class AssetCursor(
    val assetId: Long,
  )
}
