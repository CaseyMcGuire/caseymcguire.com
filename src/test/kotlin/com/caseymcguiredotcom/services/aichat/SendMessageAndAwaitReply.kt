package com.caseymcguiredotcom.services.aichat

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Sends a message, waits for the whole streamed reply, and returns the event that ends it.
 */
fun AiChatService.sendMessageAndAwaitReply(
  conversationId: String?,
  message: String,
  modelChoice: AiChatModelChoice,
): ChatStreamEvent.Complete {
  val events = runBlocking {
    sendMessageStream(conversationId, message, modelChoice, documentAssetIds = emptyList()).toList()
  }

  return events.last() as ChatStreamEvent.Complete
}
