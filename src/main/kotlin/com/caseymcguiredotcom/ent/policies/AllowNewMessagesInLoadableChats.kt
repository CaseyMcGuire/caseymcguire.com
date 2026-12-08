package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChatMessageWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Component

@Component
class AllowNewMessagesInLoadableChats : PrivacyRule<AppViewer, ReadOnlyEntClient, AiChatMessageWriteCandidate> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AiChatMessageWriteCandidate,
  ): PrivacyDecision {
    val loadableChat = context.client.aiChats
      .findById(context.viewerContext, item.chatId)
      .visibleOrNull()
      .getOrThrow()
    if (loadableChat != null) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
