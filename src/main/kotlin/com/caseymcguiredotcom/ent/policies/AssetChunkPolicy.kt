package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.ent.AssetChunk
import com.caseymcguiredotcom.ent.AssetChunkPolicyScope
import entkt.runtime.privacy.EntityPolicy
import org.springframework.stereotype.Component

@Component
class AssetChunkPolicy(
  private val allowChunksOfLoadableAssets: AllowChunksOfLoadableAssets,
) : EntityPolicy<AssetChunk, AssetChunkPolicyScope> {
  override fun configure(scope: AssetChunkPolicyScope) = scope.run {
    privacy {
      load(allowChunksOfLoadableAssets)
    }
  }
}
