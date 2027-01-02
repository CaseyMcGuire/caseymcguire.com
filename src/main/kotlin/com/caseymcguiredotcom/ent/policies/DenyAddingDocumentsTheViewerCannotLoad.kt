package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.AiChatUpdateRuleInput
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.deniedAsNull
import org.springframework.stereotype.Component

@Component
class DenyAddingDocumentsTheViewerCannotLoad : PrivacyRule<AppViewer, ReadOnlyEntClient, AiChatUpdateRuleInput> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: AiChatUpdateRuleInput,
  ): PrivacyDecision {
    val addedAssetIds = item.edgeChanges.documents.added

    if (addedAssetIds.isEmpty()) {
      return PrivacyDecision.Continue
    }

    val loadableAssetIds = context.client.assets
      .query {
        where(Asset.id `in` addedAssetIds.toList())
      }
      .all(context.viewerContext)
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()
      .map { it.id }

    if (loadableAssetIds.containsAll(addedAssetIds)) {
      return PrivacyDecision.Continue
    }
    return PrivacyDecision.Deny("A chat can only answer from documents its owner can load")
  }
}
