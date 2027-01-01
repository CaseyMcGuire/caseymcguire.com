package com.caseymcguiredotcom.lib

object LexoRank {
  private const val MIN_CHAR = 'a'
  private const val MAX_CHAR = 'z'
  private const val FIRST_CHAR = 'n'

  /**
   * A rank that sorts after `previous` and before `next`, or null when there is no room between them.
   * Insert between "n" and "p" -> "o"
   * Insert between "n" and "o" -> "nn"
   * No rank this function returns ends in "a", so there is always room before it.
   */
  fun calculateMiddle(previous: String?, next: String?): String? {
    val middle = buildMiddle(previous.orEmpty(), next)

    val sortsAfterPrevious = previous == null || middle > previous
    val sortsBeforeNext = next == null || middle < next

    return middle.takeIf { it.isNotEmpty() && sortsAfterPrevious && sortsBeforeNext }
  }

  /** Simplest use case: just put it at the end of the list */
  fun calculateNext(last: String?): String {
    if (last == null) return FIRST_CHAR.toString()

    val lastChar = last.last()
    return if (lastChar < MAX_CHAR) {
      // "n" -> "o"
      last.dropLast(1) + (lastChar + 1)
    } else {
      // "z" -> "zn"
      last + FIRST_CHAR
    }
  }

  fun generateRanks(count: Int): List<String> {
    return generateSequence(calculateNext(null)) { calculateNext(it) }
      .take(count)
      .toList()
  }

  private fun buildMiddle(previous: String, next: String?): String {
    if (next != null) {
      val sharedLength = countSharedChars(previous, next)

      if (sharedLength > 0) {
        return next.take(sharedLength) + buildMiddle(previous.drop(sharedLength), next.drop(sharedLength))
      }
    }

    val previousChar = previous.firstOrNull() ?: MIN_CHAR
    val nextChar = when {
      next == null -> MAX_CHAR + 1
      next.isEmpty() -> return ""
      else -> next.first()
    }
    val gap = nextChar - previousChar

    if (gap > 1) {
      return (previousChar + gap / 2).toString()
    }

    if (gap < 1) {
      return ""
    }

    if (next != null && next.length > 1) {
      return next.take(1)
    }

    return previousChar + buildMiddle(previous.drop(1), null)
  }

  private fun countSharedChars(previous: String, next: String): Int {
    return next.indices
      .takeWhile { index -> previous.getOrElse(index) { MIN_CHAR } == next[index] }
      .size
  }
}
