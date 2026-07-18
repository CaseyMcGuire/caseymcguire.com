package com.caseymcguiredotcom.spa.applications

import com.sparouting.contract.SpaApplicationDefinition
import com.sparouting.contract.route
import com.sparouting.contract.uuid

object AiChatSpaApplication : SpaApplicationDefinition {
  override val id = "ai_chat"
  override val name = "AI Chat"
  override val urlPrefix = "ai_chat"
  override val appRootPath = "./src/main/web-frontend/apps/AiChat/AiChatRoot"
  override val routes = listOf(
    route("", "AiChatIndex"),
    route("chat/{conversationId}", "ViewChat", parameters = listOf(uuid("conversationId")))
  )
}
