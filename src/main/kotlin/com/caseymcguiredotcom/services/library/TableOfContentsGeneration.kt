package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry

/** What came of asking AI to generate a document's table of contents. */
sealed interface TableOfContentsGeneration {
  data class Generated(val tableOfContents: List<TableOfContentsEntry>) : TableOfContentsGeneration

  /** The document's file has not been read yet, or could not be. */
  data object NotIngested : TableOfContentsGeneration

  /** The file was read but holds no text, as with a scanned book. */
  data object NoReadableText : TableOfContentsGeneration

  /** The server has no client for the model. */
  data object AiNotAvailable : TableOfContentsGeneration

  /** The request to the model failed. */
  data object AiRequestFailed : TableOfContentsGeneration

  /** The model's reply reached the length limit before the table of contents was complete. */
  data object ReplyTooLong : TableOfContentsGeneration

  /** The model answered that the document has no headings. */
  data object NoHeadingsFound : TableOfContentsGeneration

  /** The model's answer was not a table of contents this document could have. */
  data object InvalidResult : TableOfContentsGeneration
}
