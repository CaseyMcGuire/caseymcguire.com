package com.caseymcguiredotcom.db.models.wiki

import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiNode
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Component
class WikiGraphqlMapper(
  private val globalIdCodec: GlobalIdCodec,
) {
  fun toGraphqlType(wiki: Wiki): GqlWiki {
    return GqlWiki(
      id = globalIdCodec.encode(GqlWiki::class, wiki.id),
      name = wiki.name,
      createdAt = formatDate(wiki.createdAt)
    )
  }

  fun toGraphqlType(page: WikiPage): GqlWikiPage {
    return GqlWikiPage(
      id = globalIdCodec.encode(GqlWikiPage::class, page.id),
      name = page.name,
      content = page.content
    )
  }

  fun toGraphqlType(folder: WikiFolder): GqlWikiFolder {
    return GqlWikiFolder(
      id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      name = folder.name,
    )
  }

  fun toGqlWikiNode(node: WikiNode): GqlWikiNode {
    return when (node) {
      is WikiNodePage -> toGraphqlType(node.page)
      is WikiNodeFolder -> toGraphqlType(node.folder)
    }
  }

  private fun formatDate(createdAt: Instant): String {
    return createdAt
      .atZone(ZoneId.of("America/Los_Angeles"))
      .format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH))
  }
}
