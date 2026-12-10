package com.caseymcguiredotcom.auth

sealed interface AppViewer {
  data object Anonymous : AppViewer

  data class LoggedIn(val userId: Int) : AppViewer

  data object AiAgent : AppViewer
}
