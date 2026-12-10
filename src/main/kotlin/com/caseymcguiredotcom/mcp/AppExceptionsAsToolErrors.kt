package com.caseymcguiredotcom.mcp

import com.caseymcguiredotcom.lib.exceptions.EntityNotFoundException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException

fun <T> withAppExceptionsAsToolErrors(block: () -> T): T {
  try {
    return block()
  } catch (exception: EntityNotFoundException) {
    throw McpToolException(exception.message ?: "Not found")
  } catch (exception: InvalidInputException) {
    throw McpToolException(exception.message ?: "Invalid input")
  } catch (exception: PermissionDeniedException) {
    throw McpToolException(exception.message ?: "Permission denied")
  } catch (exception: UserNotLoggedInException) {
    throw McpToolException(exception.message ?: "Not signed in")
  }
}
