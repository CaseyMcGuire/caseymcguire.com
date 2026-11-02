package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SinglePageApplicationDefinition
import com.sparouting.contract.route

object AiChatSpaApplication : SinglePageApplicationDefinition {
  override val id = "ai_chat"
  override val name = "AI Chat"
  override val urlPrefix = "ai_chat"
  override val appRootPath = "./src/main/web-frontend/apps/AiChat/AiChatRoot"
  override val routes = listOf(
    route("", "AiChatIndex"),
    route("chat/{conversationId}", "ViewChat")
  )
}
