package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChatUpdateRuleInput
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import org.springframework.stereotype.Component

@Component
class DenyUpdatingOtherUsersChats : PrivacyRule<AppViewer, ReadOnlyEntClient, AiChatUpdateRuleInput> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AiChatUpdateRuleInput,
  ): PrivacyDecision {
    val viewer = context.viewer
    if (viewer is AppViewer.LoggedIn && staysWithUser(item, viewer.userId)) {
      return PrivacyDecision.Continue
    }
    return PrivacyDecision.Deny("A chat can only be updated by its owner and must stay theirs")
  }

  private fun staysWithUser(update: AiChatUpdateRuleInput, userId: Int): Boolean {
    return update.before.userId == userId && update.candidate.userId == userId
  }
}
