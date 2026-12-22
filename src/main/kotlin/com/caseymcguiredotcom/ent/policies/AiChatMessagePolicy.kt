package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AiChatMessage
import com.caseymcguiredotcom.ent.AiChatMessagePolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class AiChatMessagePolicy(
  private val allowMessagesOfLoadableChats: AllowMessagesOfLoadableChats,
  private val allowNewMessagesInLoadableChats: AllowNewMessagesInLoadableChats,
  private val newMessageIsFromUserOrAssistant: NewMessageIsFromUserOrAssistant,
  private val onlyAssistantMessageNamesModel: OnlyAssistantMessageNamesModel,
  private val effortIsAcceptedByModel: EffortIsAcceptedByModel,
) : EntityPolicy<AiChatMessage, AiChatMessagePolicyScope> {
  override fun configure(scope: AiChatMessagePolicyScope) = scope.run {
    privacy {
      load(allowMessagesOfLoadableChats)
      create(allowNewMessagesInLoadableChats)
    }
    validation {
      create(newMessageIsFromUserOrAssistant)
      create(onlyAssistantMessageNamesModel)
      create(effortIsAcceptedByModel)
    }
  }
}
