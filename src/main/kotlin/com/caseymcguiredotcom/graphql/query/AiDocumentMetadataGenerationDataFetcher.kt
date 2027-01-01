package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.FailedGenerateDocumentTableOfContents
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsInput
import com.caseymcguiredotcom.codegen.graphql.types.GenerateDocumentTableOfContentsResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulGenerateDocumentTableOfContents
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.library.TableOfContentsGeneration
import com.caseymcguiredotcom.services.library.TableOfContentsGenerator
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.InputArgument
import tools.jackson.databind.ObjectMapper
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

@DgsComponent
class AiDocumentMetadataGenerationDataFetcher(
  private val tableOfContentsGenerator: TableOfContentsGenerator,
  private val globalIdCodec: GlobalIdCodec,
  private val objectMapper: ObjectMapper,
) {
  @DgsMutation(field = DgsConstants.MUTATION.GenerateDocumentTableOfContents)
  fun generateDocumentTableOfContents(
    @InputArgument input: GenerateDocumentTableOfContentsInput,
  ): GenerateDocumentTableOfContentsResponse {
    val generation = try {
      tableOfContentsGenerator.generateTableOfContents(decodeAssetId(input.assetId))
    } catch (e: UserNotLoggedInException) {
      return toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.NOT_AUTHENTICATED,
        message = "You're not logged in. Please log in and try again.",
      )
    } catch (e: EntityNotFoundException) {
      return toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.ASSET_NOT_FOUND,
        message = "That asset could not be found.",
      )
    }

    return when (generation) {
      is TableOfContentsGeneration.Generated -> SuccessfulGenerateDocumentTableOfContents(
        tableOfContents = objectMapper.valueToTree(generation.tableOfContents),
      )
      TableOfContentsGeneration.NotIngested -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.NOT_INGESTED,
        message = "This file has not been processed, so there is nothing to read a table of contents from.",
      )
      TableOfContentsGeneration.NoReadableText -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.NO_READABLE_TEXT,
        message = "This file has no readable text, so a table of contents can't be generated for it.",
      )
      TableOfContentsGeneration.AiNotAvailable -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.AI_NOT_AVAILABLE,
        message = "AI is not set up on this server.",
      )
      TableOfContentsGeneration.AiRequestFailed -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.AI_REQUEST_FAILED,
        message = "The request to AI failed. Try again.",
      )
      TableOfContentsGeneration.ReplyTooLong -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.REPLY_TOO_LONG,
        message = "This document's table of contents is too long to generate.",
      )
      TableOfContentsGeneration.NoHeadingsFound -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.NO_HEADINGS_FOUND,
        message = "No headings were found in this document.",
      )
      TableOfContentsGeneration.InvalidResult -> toFailure(
        reason = GenerateDocumentTableOfContentsFailureReason.INVALID_RESULT,
        message = "Couldn't generate a table of contents. Try again.",
      )
    }
  }

  private fun toFailure(
    reason: GenerateDocumentTableOfContentsFailureReason,
    message: String,
  ): FailedGenerateDocumentTableOfContents {
    return FailedGenerateDocumentTableOfContents(
      reason = reason,
      userFacingErrorMessage = message,
    )
  }

  private fun decodeAssetId(assetId: String): Long {
    return globalIdCodec.decodeLongOrNull(assetId, GqlAsset::class)
      ?: throw EntityNotFoundException("Asset not found")
  }
}
