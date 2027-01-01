package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry

/** What came of asking AI to propose a document's table of contents. */
sealed interface TableOfContentsProposal {
  data class Proposed(val tableOfContents: List<TableOfContentsEntry>) : TableOfContentsProposal

  /** The document's file has not been read yet, or could not be. */
  data object NotIngested : TableOfContentsProposal

  /** The file was read but holds no text, as with a scanned book. */
  data object NoReadableText : TableOfContentsProposal

  /** The server has no client for the model. */
  data object AiNotAvailable : TableOfContentsProposal

  /** The request to the model failed. */
  data object AiRequestFailed : TableOfContentsProposal

  /** The model answered that the document has no headings. */
  data object NoHeadingsFound : TableOfContentsProposal

  /** The model's answer was not a table of contents this document could have. */
  data object InvalidProposal : TableOfContentsProposal
}
