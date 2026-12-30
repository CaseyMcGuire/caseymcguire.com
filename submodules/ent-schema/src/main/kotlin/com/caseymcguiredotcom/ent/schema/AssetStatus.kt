package com.caseymcguiredotcom.ent.schema

/**
 * Where an asset is in its life. canChangeTo holds the allowed moves.
 *
 * ```
 *   PENDING ──file confirmed──▶ UPLOADED ──claimed──▶ INGESTING ──chunks written──▶ INGESTED
 *      │                           ▲                    │   ▲                          │
 *      │                           └──orphaned by a─────┤   ├──────re-ingested─────────┘
 *      │                              restart           │   │
 *      └──upload failed or──▶ FAILED                    │   └──retried by hand──┐
 *         never finished                                │                       │
 *                                                       └──error──▶ INGESTION_FAILED
 * ```
 *
 * FAILED is final.
 */
enum class AssetStatus {
  PENDING,
  UPLOADED,
  FAILED,
  INGESTING,
  INGESTED,
  INGESTION_FAILED;

  fun canChangeTo(next: AssetStatus): Boolean {
    return next in getNextStatuses()
  }

  private fun getNextStatuses(): Set<AssetStatus> {
    return when (this) {
      PENDING -> setOf(UPLOADED, FAILED)
      UPLOADED -> setOf(INGESTING)
      FAILED -> emptySet()
      INGESTING -> setOf(INGESTED, INGESTION_FAILED, UPLOADED)
      INGESTED -> setOf(INGESTING)
      INGESTION_FAILED -> setOf(INGESTING)
    }
  }
}
