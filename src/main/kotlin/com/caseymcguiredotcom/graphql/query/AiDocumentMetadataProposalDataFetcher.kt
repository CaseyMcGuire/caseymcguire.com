package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.FailedProposeDocumentTableOfContents
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsFailureReason
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsInput
import com.caseymcguiredotcom.codegen.graphql.types.ProposeDocumentTableOfContentsResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulProposeDocumentTableOfContents
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.library.TableOfContentsProposal
import com.caseymcguiredotcom.services.library.TableOfContentsProposer
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.InputArgument
import tools.jackson.databind.ObjectMapper
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

@DgsComponent
class AiDocumentMetadataProposalDataFetcher(
  private val tableOfContentsProposer: TableOfContentsProposer,
  private val globalIdCodec: GlobalIdCodec,
  private val objectMapper: ObjectMapper,
) {
  @DgsMutation(field = DgsConstants.MUTATION.ProposeDocumentTableOfContents)
  fun proposeDocumentTableOfContents(
    @InputArgument input: ProposeDocumentTableOfContentsInput,
  ): ProposeDocumentTableOfContentsResponse {
    val proposal = try {
      tableOfContentsProposer.proposeTableOfContents(decodeAssetId(input.assetId))
    } catch (e: UserNotLoggedInException) {
      return toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.NOT_AUTHENTICATED,
        message = "You're not logged in. Please log in and try again.",
      )
    } catch (e: EntityNotFoundException) {
      return toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.ASSET_NOT_FOUND,
        message = "That asset could not be found.",
      )
    }

    return when (proposal) {
      is TableOfContentsProposal.Proposed -> SuccessfulProposeDocumentTableOfContents(
        tableOfContents = objectMapper.valueToTree(proposal.tableOfContents),
      )
      TableOfContentsProposal.NotIngested -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.NOT_INGESTED,
        message = "This file has not been processed, so there is nothing to read a table of contents from.",
      )
      TableOfContentsProposal.NoReadableText -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.NO_READABLE_TEXT,
        message = "This file has no readable text, so a table of contents can't be proposed for it.",
      )
      TableOfContentsProposal.AiNotAvailable -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.AI_NOT_AVAILABLE,
        message = "AI is not set up on this server.",
      )
      TableOfContentsProposal.AiRequestFailed -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.AI_REQUEST_FAILED,
        message = "The request to AI failed. Try again.",
      )
      TableOfContentsProposal.NoHeadingsFound -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.NO_HEADINGS_FOUND,
        message = "No headings were found in this document.",
      )
      TableOfContentsProposal.InvalidProposal -> toFailure(
        reason = ProposeDocumentTableOfContentsFailureReason.INVALID_PROPOSAL,
        message = "Couldn't propose a table of contents. Try again.",
      )
    }
  }

  private fun toFailure(
    reason: ProposeDocumentTableOfContentsFailureReason,
    message: String,
  ): FailedProposeDocumentTableOfContents {
    return FailedProposeDocumentTableOfContents(
      reason = reason,
      userFacingErrorMessage = message,
    )
  }

  private fun decodeAssetId(assetId: String): Long {
    return globalIdCodec.decodeLongOrNull(assetId, GqlAsset::class)
      ?: throw EntityNotFoundException("Asset not found")
  }
}
