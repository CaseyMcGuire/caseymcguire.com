package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.PrivacyRuleContext

fun viewerIsAdmin(context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>): Boolean {
  val viewer = context.viewer
  if (viewer !is AppViewer.LoggedIn) {
    return false
  }

  val user = context.client.users
    .findById(context.viewerContext, viewer.userId)
    .getOrThrow()

  return user?.role == Role.ADMIN
}
