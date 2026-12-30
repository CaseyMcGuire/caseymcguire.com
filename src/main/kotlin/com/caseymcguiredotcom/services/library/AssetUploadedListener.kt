package com.caseymcguiredotcom.services.library

import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class AssetUploadedListener(
  private val assetIngestionQueue: AssetIngestionQueue,
) {
  @EventListener
  fun queueForIngestion(event: AssetUploadedEvent) {
    assetIngestionQueue.add(event.assetId)
  }
}
