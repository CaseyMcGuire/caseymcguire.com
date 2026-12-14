package com.caseymcguiredotcom.graphql

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.Base64

class GlobalIdCodecTest {
  private class Page
  private class Folder

  private val globalIdCodec = GlobalIdCodec()

  @Test
  fun `a global id is the Base64 form of the type's name and the id`() {
    val globalId = globalIdCodec.encode(Page::class, 12)

    assertThat(globalId).isEqualTo(encodeBase64("Page:12"))
  }

  @Test
  fun `decoding a global id of the given type gives back the id`() {
    val globalId = globalIdCodec.encode(Page::class, 12)

    assertThat(globalIdCodec.decodeOrNull(globalId, Page::class)).isEqualTo(12)
  }

  @Test
  fun `decoding gives null for another type's id, an id that is not a number, and text that is not a global id`() {
    assertThat(globalIdCodec.decodeOrNull(globalIdCodec.encode(Folder::class, 12), Page::class)).isNull()
    assertThat(globalIdCodec.decodeOrNull(encodeBase64("Page:twelve"), Page::class)).isNull()
    assertThat(globalIdCodec.decodeOrNull("not-a-global-id", Page::class)).isNull()
  }

  @Test
  fun `decodeOrThrow gives the id, and throws for a global id of another type`() {
    val globalId = globalIdCodec.encode(Page::class, 12)

    assertThat(globalIdCodec.decodeOrThrow(globalId, Page::class)).isEqualTo(12)
    assertThatThrownBy { globalIdCodec.decodeOrThrow(globalId, Folder::class) }
      .isInstanceOf(IllegalArgumentException::class.java)
      .hasMessage("Invalid Global ID for Folder: $globalId")
  }

  @Test
  fun `parsing a global id gives its type name and id`() {
    val globalId = globalIdCodec.encode(Folder::class, 3)

    assertThat(globalIdCodec.parseOrNull(globalId)).isEqualTo(GlobalId(type = "Folder", id = "3"))
  }

  @Test
  fun `parsing gives null for text that is not Base64 or does not hold one type and one id`() {
    assertThat(globalIdCodec.parseOrNull("not-a-global-id")).isNull()
    assertThat(globalIdCodec.parseOrNull(encodeBase64("Page"))).isNull()
    assertThat(globalIdCodec.parseOrNull(encodeBase64("Page:12:extra"))).isNull()
  }

  @Test
  fun `parseOrThrow gives the global id, and throws for text that is not one`() {
    val globalId = globalIdCodec.encode(Folder::class, 3)

    assertThat(globalIdCodec.parseOrThrow(globalId)).isEqualTo(GlobalId(type = "Folder", id = "3"))
    assertThatThrownBy { globalIdCodec.parseOrThrow("not-a-global-id") }
      .isInstanceOf(IllegalArgumentException::class.java)
      .hasMessage("Invalid Global ID: not-a-global-id")
  }

  private fun encodeBase64(text: String): String {
    return Base64.getEncoder().encodeToString(text.toByteArray())
  }
}
