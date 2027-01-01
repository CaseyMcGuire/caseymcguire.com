package com.caseymcguiredotcom.graphql

import org.springframework.stereotype.Component
import java.util.Base64
import kotlin.reflect.KClass

/** Encodes and decodes global ids: the Base64 form of a type name and a database id, such as "GqlWikiPage:12". */
@Component
class GlobalIdCodec {
  fun encode(type: KClass<*>, id: Int): String {
    return encode(type, id.toLong())
  }

  fun encode(type: KClass<*>, id: Long): String {
    val typeName = type.simpleName
      ?: error("Cannot create a global id for an anonymous class")

    return Base64.getEncoder().encodeToString("$typeName:$id".toByteArray())
  }

  /** Null when the string is not a global id of the given type. */
  fun decodeOrNull(globalId: String, type: KClass<*>): Int? {
    return findIdOfType(globalId, type)?.toIntOrNull()
  }

  /** Null when the string is not a global id of the given type. */
  fun decodeLongOrNull(globalId: String, type: KClass<*>): Long? {
    return findIdOfType(globalId, type)?.toLongOrNull()
  }

  fun decodeOrThrow(globalId: String, type: KClass<*>): Int {
    return decodeOrNull(globalId, type)
      ?: throw IllegalArgumentException("Invalid Global ID for ${type.simpleName}: $globalId")
  }

  /** Null when the string is not a global id of any type. */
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

  private fun findIdOfType(globalId: String, type: KClass<*>): String? {
    val parsedGlobalId = parseOrNull(globalId)

    if (parsedGlobalId == null || parsedGlobalId.type != type.simpleName) {
      return null
    }

    return parsedGlobalId.id
  }

  private fun decodeBase64OrNull(text: String): String? {
    return try {
      String(Base64.getDecoder().decode(text))
    } catch (exception: IllegalArgumentException) {
      null
    }
  }
}
