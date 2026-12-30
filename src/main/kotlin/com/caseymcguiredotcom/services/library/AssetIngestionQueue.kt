package com.caseymcguiredotcom.services.library

interface AssetIngestionQueue {
  fun add(assetId: Long)
}
