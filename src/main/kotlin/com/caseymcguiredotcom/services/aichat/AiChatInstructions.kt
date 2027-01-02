package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.library.getLoadedMetadata
import org.springframework.stereotype.Component
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

/**
 * Writes the instructions sent to the model ahead of a chat's messages. They are not saved with
 * the chat, so a change to the wording reaches chats that already exist.
 */
@Component
class AiChatInstructions(
  private val globalIdCodec: GlobalIdCodec,
) {
  companion object {
    private const val GENERAL_INSTRUCTIONS =
      "You are the assistant in a personal chat app. The user has a library of uploaded PDF documents, " +
      "mostly books, which you can search and read with the library tools. Use those tools when a question " +
      "is about the user's documents or could be answered from them, and answer from what you know " +
      "otherwise. When you use what a document says, name the document and the page it is on. When the " +
      "library has nothing on the question, say so instead of guessing what the documents say. " +
      "Your replies are shown as Markdown. Use it where it helps, with a fenced code block for code. " +
      "Do not write HTML or LaTeX, which are not drawn."

    private const val CHAT_DOCUMENTS_INTRODUCTION =
      "The user started this chat to ask about the documents listed here, which are in their library:"

    private const val CHAT_DOCUMENTS_INSTRUCTIONS =
      "Answer from these documents. Give search_library their ids as assetIds so that it searches only " +
      "them, and do not search, list or read any other document unless the user asks for one. " +
      "You may add what you know from elsewhere when it helps. When you do, say which parts come " +
      "from the documents and which do not."
  }

  /** The instructions for a chat that answers from the given documents, which may be none. */
  fun write(chatDocuments: List<Asset>): String {
    if (chatDocuments.isEmpty()) {
      return GENERAL_INSTRUCTIONS
    }

    val documentLines = chatDocuments.joinToString("\n") { describeDocument(it) }

    return listOf(
      GENERAL_INSTRUCTIONS,
      "$CHAT_DOCUMENTS_INTRODUCTION\n$documentLines",
      CHAT_DOCUMENTS_INSTRUCTIONS,
    ).joinToString("\n\n")
  }

  private fun describeDocument(document: Asset): String {
    val assetId = globalIdCodec.encode(GqlAsset::class, document.id)

    return "- \"${document.getLoadedMetadata().displayName}\" (assetId: $assetId)"
  }
}
