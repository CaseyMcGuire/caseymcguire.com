package com.caseymcguiredotcom.services.library

sealed interface DocumentChange {
  data class SetDisplayName(val displayName: String) : DocumentChange
}
