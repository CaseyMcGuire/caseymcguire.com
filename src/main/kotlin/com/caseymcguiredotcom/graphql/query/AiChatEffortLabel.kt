package com.caseymcguiredotcom.graphql.query

fun toEffortLabel(effort: String): String {
  return when (effort) {
    "minimal" -> "Minimal"
    "low" -> "Low"
    "medium" -> "Medium"
    "high" -> "High"
    "xhigh" -> "Extra High"
    "max" -> "Max"
    else -> error("No label for the effort \"$effort\"")
  }
}
