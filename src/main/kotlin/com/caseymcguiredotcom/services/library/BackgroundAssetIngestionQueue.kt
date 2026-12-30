package com.caseymcguiredotcom.services.library

import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.stereotype.Component

@Component
class BackgroundAssetIngestionQueue(
  private val assetIngestionService: AssetIngestionService,
) : AssetIngestionQueue {
  companion object {
    private const val ASSETS_INGESTED_AT_ONCE = 1
  }

  private val log = LoggerFactory.getLogger(BackgroundAssetIngestionQueue::class.java)

  private val executor = ThreadPoolTaskExecutor().apply {
    corePoolSize = ASSETS_INGESTED_AT_ONCE
    maxPoolSize = ASSETS_INGESTED_AT_ONCE
    setThreadNamePrefix("asset-ingestion-")
    initialize()
  }

  override fun add(assetId: Long) {
    executor.execute {
      try {
        assetIngestionService.ingest(assetId)
      } catch (e: Exception) {
        log.error("Ingestion of asset {} stopped unexpectedly", assetId, e)
      }
    }
  }

  @PreDestroy
  fun stop() {
    executor.shutdown()
  }
}
