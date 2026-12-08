package com.caseymcguiredotcom.lib

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LexoRankTest {

  @Test
  fun `the first rank in an empty list is a`() {
    assertThat(LexoRank.calculateNext(null)).isEqualTo("a")
  }

  @Test
  fun `the rank after one that ends below z moves its last letter up by one`() {
    assertThat(LexoRank.calculateNext("a")).isEqualTo("b")
    assertThat(LexoRank.calculateNext("ay")).isEqualTo("az")
  }

  @Test
  fun `the rank after one that ends in z adds a letter`() {
    assertThat(LexoRank.calculateNext("z")).isEqualTo("za")
    assertThat(LexoRank.calculateNext("az")).isEqualTo("aza")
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
  fun `the rank before a first one that is not a sorts before it`() {
    assertThat(LexoRank.calculateMiddle(null, "b")).isLessThan("b")
    assertThat(LexoRank.calculateMiddle(null, "c")).isLessThan("c")
  }
}
