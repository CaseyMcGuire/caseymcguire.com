package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AiChat
import com.caseymcguiredotcom.ent.AiChatPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class AiChatPolicy(
  private val denyLoadingOtherUsersChats: DenyLoadingOtherUsersChats,
  private val denyCreatingChatsForOtherUsers: DenyCreatingChatsForOtherUsers,
  private val denyUpdatingOtherUsersChats: DenyUpdatingOtherUsersChats,
  private val denyAddingDocumentsTheViewerCannotLoad: DenyAddingDocumentsTheViewerCannotLoad,
  private val requireAdminViewer: RequireAdminViewer,
) : EntityPolicy<AiChat, AiChatPolicyScope> {
  override fun configure(scope: AiChatPolicyScope) = scope.run {
    privacy {
      load(denyLoadingOtherUsersChats, requireAdminViewer)
      create(denyCreatingChatsForOtherUsers, requireAdminViewer)
      update(denyUpdatingOtherUsersChats, denyAddingDocumentsTheViewerCannotLoad, requireAdminViewer)
    }
  }
}
