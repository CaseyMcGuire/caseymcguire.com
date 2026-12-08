package com.caseymcguiredotcom.db.models.wiki

import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiNode
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.WikiPage
import com.caseymcguiredotcom.graphql.toGlobalId
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Wiki.toGraphqlType(): GqlWiki {
  return GqlWiki(
    id = toGlobalId(GqlWiki::class.simpleName!!, this.id),
    name = this.name,
    createdAt = formatDate(this.createdAt)
  )
}

fun WikiPage.toGraphqlType(): GqlWikiPage {
  return GqlWikiPage(
    id = toGlobalId(GqlWikiPage::class.simpleName!!, this.id),
    name = this.name,
    content = this.content
  )
}

fun WikiNode.toGqlWikiNode(): GqlWikiNode {
  return when (this) {
    is WikiNodePage -> {
      GqlWikiPage(
        id = toGlobalId(GqlWikiPage::class.simpleName!!, this.page.id),
        name = this.page.name,
        content = this.page.content
      )
    }
    is WikiNodeFolder -> {
      GqlWikiFolder(
        id = toGlobalId(GqlWikiFolder::class.simpleName!!, this.folder.id),
        name = this.folder.name,
      )
    }
  }
}

fun WikiFolder.toGraphqlType(): GqlWikiFolder {
  return GqlWikiFolder(
    id = toGlobalId(GqlWikiFolder::class.simpleName!!, this.id),
    name = this.name,
  )
}

private fun formatDate(createdAt: Instant): String {
  return createdAt
    .atZone(ZoneId.of("America/Los_Angeles"))
    .format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH))
}
