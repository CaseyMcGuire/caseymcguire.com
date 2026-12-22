package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.schema.AiChatModel

data class AiChatModelChoice(
  val model: AiChatModel,
  val effort: String?,
)
