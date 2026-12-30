package com.caseymcguiredotcom.services.library

data class TextChunk(
  val position: Int,
  val pageNumber: Int,
  val content: String,
)
