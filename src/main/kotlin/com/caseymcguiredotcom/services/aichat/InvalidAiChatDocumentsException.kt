package com.caseymcguiredotcom.services.aichat

/** Thrown when the documents given for a chat cannot be the ones it answers from. */
class InvalidAiChatDocumentsException(val reason: Reason) : Exception("A chat's documents are not valid: $reason") {
  enum class Reason {
    DOCUMENT_NOT_FOUND,
    TOO_MANY_DOCUMENTS,
    DOCUMENTS_CANNOT_CHANGE,
  }
}
