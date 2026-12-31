package com.caseymcguiredotcom.lib.exceptions

class InvalidInputException(
  val input: String,
  val field: String? = null,
) : Exception(input)
