package com.caseymcguiredotcom

import com.caseymcguiredotcom.services.library.AssetIngestionQueue
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.util.concurrent.CopyOnWriteArrayList

@Component
@Primary
class FakeAssetIngestionQueue : AssetIngestionQueue {
  val addedAssetIds = CopyOnWriteArrayList<Long>()

  override fun add(assetId: Long) {
    addedAssetIds.add(assetId)
  }
}
