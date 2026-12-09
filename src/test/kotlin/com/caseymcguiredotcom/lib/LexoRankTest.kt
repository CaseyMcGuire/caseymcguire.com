package com.caseymcguiredotcom.lib

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LexoRankTest {

  @Test
  fun `the first rank in an empty list is n`() {
    assertThat(LexoRank.calculateNext(null)).isEqualTo("n")
  }

  @Test
  fun `the rank after one that ends below z moves its last letter up by one`() {
    assertThat(LexoRank.calculateNext("a")).isEqualTo("b")
    assertThat(LexoRank.calculateNext("ay")).isEqualTo("az")
  }

  @Test
  fun `the rank after one that ends in z adds a letter that leaves room before it`() {
    assertThat(LexoRank.calculateNext("z")).isEqualTo("zn")
    assertThat(LexoRank.calculateNext("az")).isEqualTo("azn")
    assertThat(LexoRank.calculateMiddle("z", "zn")).isGreaterThan("z").isLessThan("zn")
  }

  @Test
  fun `the rank between two ranks with a letter between them is that letter`() {
    assertThat(LexoRank.calculateMiddle("a", "c")).isEqualTo("b")
  }

  @Test
  fun `the rank between two ranks sorts after the first and before the second`() {
    val neighbours = listOf(
      "a" to "b",
      "y" to "z",
      "a" to "an",
      "an" to "b",
      "az" to "b",
      "a" to "ab",
    )

    assertThat(neighbours).allSatisfy { (previous, next) ->
      assertThat(LexoRank.calculateMiddle(previous, next))
        .isGreaterThan(previous)
        .isLessThan(next)
    }
  }

  @Test
  fun `the rank between two ranks that start the same keeps what they share`() {
    assertThat(LexoRank.calculateMiddle("ab", "ad")).isEqualTo("ac")
    assertThat(LexoRank.calculateMiddle("ab", "ac"))
      .startsWith("ab")
      .isGreaterThan("ab")
      .isLessThan("ac")
  }

  @Test
  fun `the rank after the last one sorts after it`() {
    assertThat(LexoRank.calculateMiddle("a", null)).isGreaterThan("a")
    assertThat(LexoRank.calculateMiddle("z", null)).isGreaterThan("z")
  }

  @Test
  fun `the rank before a first one sorts before it`() {
    assertThat(LexoRank.calculateMiddle(null, "b")).isLessThan("b")
    assertThat(LexoRank.calculateMiddle(null, "c")).isLessThan("c")
    assertThat(LexoRank.calculateMiddle(null, "n")).isLessThan("n")
    assertThat(LexoRank.calculateMiddle(null, "ab")).isLessThan("ab")
  }

  @Test
  fun `there is no rank before a, or between z and za`() {
    assertThat(LexoRank.calculateMiddle(null, "a")).isNull()
    assertThat(LexoRank.calculateMiddle("z", "za")).isNull()
    assertThat(LexoRank.calculateMiddle("b", "b")).isNull()
  }

  @Test
  fun `repeatedly placing a rank first, or between the same two, always finds room`() {
    var first = LexoRank.calculateNext(null)
    var second = LexoRank.calculateNext(first)

    repeat(200) {
      val beforeFirst = checkNotNull(LexoRank.calculateMiddle(null, first))
      assertThat(beforeFirst).isLessThan(first)
      first = beforeFirst

      val between = checkNotNull(LexoRank.calculateMiddle(first, second))
      assertThat(between).isGreaterThan(first).isLessThan(second)
      second = between
    }
  }

  @Test
  fun `generates ranks in order with room between each and before the first`() {
    val ranks = LexoRank.generateRanks(40)

    assertThat(ranks).isSorted().doesNotHaveDuplicates().hasSize(40)
    assertThat(LexoRank.calculateMiddle(null, ranks.first())).isNotNull()
    assertThat(ranks.zipWithNext()).allSatisfy { (previous, next) ->
      assertThat(LexoRank.calculateMiddle(previous, next)).isGreaterThan(previous).isLessThan(next)
    }
  }
}
