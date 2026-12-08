package com.caseymcguiredotcom

import entkt.runtime.result.EntMutationPrivacyDeniedException
import entkt.runtime.result.EntPrivacyDeniedException
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import entkt.runtime.result.ReadResult
import org.assertj.core.api.Assertions.assertThat

fun assertWriteDenied(result: MutationResult<*>) {
  assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
  assertThat((result as MutationResult.Failed).exception)
    .isInstanceOf(EntMutationPrivacyDeniedException::class.java)
}

fun assertLoadDenied(result: ReadResult<*>) {
  assertThat(result).isInstanceOf(ReadResult.Failed::class.java)
  assertThat((result as ReadResult.Failed).exception)
    .isInstanceOf(EntPrivacyDeniedException::class.java)
}

fun assertRejectedForField(result: MutationResult<*>, field: String) {
  assertThat(result).isInstanceOf(MutationResult.Failed::class.java)

  val exception = (result as MutationResult.Failed).exception
  assertThat(exception).isInstanceOf(EntValidationException::class.java)
  assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly(field)
}
