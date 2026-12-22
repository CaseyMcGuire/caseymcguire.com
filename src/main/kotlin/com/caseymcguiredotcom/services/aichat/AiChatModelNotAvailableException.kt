package com.caseymcguiredotcom.services.aichat

import com.caseymcguiredotcom.ent.schema.AiChatModel

class AiChatModelNotAvailableException(model: AiChatModel) : Exception("${model.name} is not available")
