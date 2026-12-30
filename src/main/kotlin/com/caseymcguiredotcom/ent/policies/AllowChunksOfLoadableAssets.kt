package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.auth.AppViewer
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.ReadOnlyEntClient
import entkt.runtime.privacy.BatchPrivacyRule
import entkt.runtime.privacy.PrivacyDecision
import entkt.runtime.privacy.PrivacyRuleContext
import entkt.runtime.result.deniedAsNull
import entkt.runtime.rule.RuleBatch
import entkt.runtime.rule.RuleDecisions
import org.springframework.stereotype.Component

@Component
class AllowChunksOfLoadableAssets : BatchPrivacyRule<AppViewer, ReadOnlyEntClient, AssetChunk> {
  override fun runBatch(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    batch: RuleBatch<AssetChunk>,
  ): RuleDecisions<PrivacyDecision> {
    val loadableAssetIds = fetchLoadableAssetIds(context, batch)

    return batch.decideEach { chunk ->
      if (chunk.assetId in loadableAssetIds) {
        PrivacyDecision.Allow
      } else {
        PrivacyDecision.Continue
      }
    }
  }

  private fun fetchLoadableAssetIds(
    context: PrivacyRuleContext<AppViewer, ReadOnlyEntClient>,
    chunks: List<AssetChunk>,
  ): Set<Long> {
    val assetIds = chunks.map { it.assetId }.distinct()

    return context.client.assets
      .query {
        where(Asset.id `in` assetIds)
      }
      .all(context.viewerContext)
      .deniedAsNull()
      .getOrThrow()
      .filterNotNull()
      .map { it.id }
      .toSet()
  }
}
