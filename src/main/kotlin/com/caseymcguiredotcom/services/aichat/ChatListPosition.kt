package com.caseymcguiredotcom.services.aichat

import java.time.Instant
import java.util.UUID

data class ChatListPosition(
  val updatedAt: Instant,
  val conversationId: UUID,
)
