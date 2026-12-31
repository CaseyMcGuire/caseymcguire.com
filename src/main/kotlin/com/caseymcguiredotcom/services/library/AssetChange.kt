package com.caseymcguiredotcom.services.library

sealed interface AssetChange {
  data class SetDisplayName(val displayName: String) : AssetChange
}
