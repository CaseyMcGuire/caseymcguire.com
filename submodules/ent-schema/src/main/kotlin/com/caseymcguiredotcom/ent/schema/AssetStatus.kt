package com.caseymcguiredotcom.ent.schema

enum class AssetStatus {
  PENDING,
  UPLOADED,
  FAILED;

  fun canChangeTo(next: AssetStatus): Boolean {
    return when (this) {
      PENDING -> next == UPLOADED || next == FAILED
      UPLOADED -> false
      FAILED -> false
    }
  }
}
