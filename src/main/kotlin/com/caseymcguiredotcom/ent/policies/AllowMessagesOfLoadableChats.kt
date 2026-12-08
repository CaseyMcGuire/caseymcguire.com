package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.BatchPrivacyRule
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.deniedAsNull
import entkt.runtime.rule.RuleBatch
import entkt.runtime.rule.RuleDecisions
import org.springframework.stereotype.Component

@Component
class AllowMessagesOfLoadableChats : BatchPrivacyRule<AppViewer, ReadOnlyEntClient, AiChatMessage> {
  override fun runBatch(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    batch: RuleBatch<AiChatMessage>,
  ): RuleDecisions<PrivacyDecision> {
    val loadableChatIds = fetchLoadableChatIds(context, batch)
    return batch.decideEach { message ->
      if (message.chatId in loadableChatIds) {
        PrivacyDecision.Allow
      } else {
        PrivacyDecision.Continue
      }
    }
  }

  private fun fetchLoadableChatIds(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    messages: List<AiChatMessage>,
  ): Set<Long> {
    val chatIds = messages.map { it.chatId }.distinct()
    return context.client.aiChats
      .query {
        where(AiChat.id `in` chatIds)
      }
      .all(context.viewerContext)
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()
      .map { it.id }
      .toSet()
  }
}
