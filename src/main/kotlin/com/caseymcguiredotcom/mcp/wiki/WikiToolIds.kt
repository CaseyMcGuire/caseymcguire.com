package com.caseymcguiredotcom.mcp.wiki

import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.graphql.GlobalId
import com.caseymcguiredotcom.graphql.query.WikiGlobalId
import com.caseymcguiredotcom.graphql.toGlobalId
import com.caseymcguiredotcom.mcp.McpToolException
import kotlin.reflect.KClass

// The MCP tools take and return the GraphQL API's global ids,
// so that one id names a wiki, a folder or a page in both APIs.

fun encodeWikiId(wikiId: Int): String {
  return toGlobalId(GqlWiki::class, wikiId)
}

fun encodeFolderId(folderId: Int): String {
  return toGlobalId(GqlWikiFolder::class, folderId)
}

fun encodePageId(pageId: Int): String {
  return toGlobalId(GqlWikiPage::class, pageId)
}

fun decodeWikiId(id: String): Int {
  return decodeId(id, GqlWiki::class, "wiki")
}

fun decodeFolderId(id: String): Int {
  return decodeId(id, GqlWikiFolder::class, "folder")
}

fun decodePageId(id: String): Int {
  return decodeId(id, GqlWikiPage::class, "page")
}

// A page's or a folder's id, for the tools that take either.
fun decodeItemId(id: String): WikiGlobalId {
  return try {
    WikiGlobalId.fromString(id)
  } catch (exception: IllegalArgumentException) {
    throw McpToolException("$id is not a page or folder id")
  }
}

private fun decodeId(id: String, type: KClass<*>, typeName: String): Int {
  val globalId = parseGlobalIdOrNull(id)

  if (globalId == null || globalId.type != type.simpleName) {
    throw McpToolException("$id is not a $typeName id")
  }

  return globalId.id.toIntOrNull()
    ?: throw McpToolException("$id is not a $typeName id")
}

private fun parseGlobalIdOrNull(id: String): GlobalId? {
  return try {
    GlobalId.fromString(id)
  } catch (exception: IllegalArgumentException) {
    null
  }
}
