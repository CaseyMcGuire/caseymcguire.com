package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.DocumentMetadataWriteCandidate
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRule
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.visibleOrNull
import org.springframework.stereotype.Component

@Component
class AllowNewMetadataOfLoadableAssets : PrivacyRule<AppViewer, ReadOnlyEntClient, DocumentMetadataWriteCandidate> {
  override fun run(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    item: DocumentMetadataWriteCandidate,
  ): PrivacyDecision {
    val loadableAsset = context.client.assets
      .findById(context.viewerContext, item.assetId)
      .visibleOrNull()
      .getOrThrow()
    if (loadableAsset != null) {
      return PrivacyDecision.Allow
    }
    return PrivacyDecision.Continue
  }
}
