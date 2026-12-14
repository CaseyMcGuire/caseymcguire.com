package com.caseymcguiredotcom.graphql

import org.springframework.stereotype.Component
import java.util.Base64
import kotlin.reflect.KClass

// Encodes and decodes global ids: the Base64 form of a type name and a database id, such as "GqlWikiPage:12".
@Component
class GlobalIdCodec {
  fun encode(type: KClass<*>, id: Int): String {
    val typeName = type.simpleName
      ?: error("Cannot create a global id for an anonymous class")

    return Base64.getEncoder().encodeToString("$typeName:$id".toByteArray())
  }

  // Null when the string is not a global id of the given type.
  fun decodeOrNull(globalId: String, type: KClass<*>): Int? {
    val parsedGlobalId = parseOrNull(globalId)

    if (parsedGlobalId == null || parsedGlobalId.type != type.simpleName) {
      return null
    }

    return parsedGlobalId.id.toIntOrNull()
  }

  fun decodeOrThrow(globalId: String, type: KClass<*>): Int {
    return decodeOrNull(globalId, type)
      ?: throw IllegalArgumentException("Invalid Global ID for ${type.simpleName}: $globalId")
  }

  // Null when the string is not a global id of any type.
  fun parseOrNull(globalId: String): GlobalId? {
    val parts = decodeBase64OrNull(globalId)?.split(":")

    if (parts == null || parts.size != 2) {
      return null
    }

    return GlobalId(type = parts[0], id = parts[1])
  }

  fun parseOrThrow(globalId: String): GlobalId {
    return parseOrNull(globalId)
      ?: throw IllegalArgumentException("Invalid Global ID: $globalId")
  }

  private fun decodeBase64OrNull(text: String): String? {
    return try {
      String(Base64.getDecoder().decode(text))
    } catch (exception: IllegalArgumentException) {
      null
    }
  }
}
