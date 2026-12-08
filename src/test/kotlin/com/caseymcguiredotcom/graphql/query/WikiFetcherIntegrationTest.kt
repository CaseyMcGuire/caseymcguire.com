package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.db.models.wiki.toGraphqlType
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.graphql.dataloaders.FolderIdToChildrenDataLoader
import com.caseymcguiredotcom.graphql.toGlobalId
import com.caseymcguiredotcom.services.WikiService
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import entkt.runtime.privacy.ViewerContext
import graphql.schema.DataFetchingEnvironmentImpl
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.security.core.context.SecurityContextHolder
import java.time.Instant
import java.util.UUID

class WikiFetcherIntegrationTest @Autowired constructor(
  private val wikiFetcher: WikiFetcher,
  private val folderIdToChildrenDataLoader: FolderIdToChildrenDataLoader,
  private val wikiService: WikiService,
  private val entClient: EntClient,
  private val applicationContext: ApplicationContext,
) : AbstractIntegrationTest() {

  private val testUsers = TestUsers(entClient)

  @AfterEach
  fun logOut() {
    SecurityContextHolder.clearContext()
  }

  @Test
  fun `wikiById returns the wiki with its creation date in Pacific time`() {
    val wiki = entClient.wikis
      .create(name = generateWikiName()) {
        createdAt = Instant.parse("2026-01-01T07:59:59Z")
      }
      .saveAndLoad(ViewerContext.privacyBypass_DANGEROUS("test wiki setup"))
      .getOrThrow()

    val gqlWiki = wikiFetcher.wikiById(toGlobalId(GqlWiki::class, wiki.id))

    assertThat(gqlWiki).isEqualTo(
      GqlWiki(
        id = toGlobalId(GqlWiki::class, wiki.id),
        name = wiki.name,
        createdAt = "December 31, 2025",
      )
    )
  }

  @Test
  fun `wikiPageById returns the page to an anonymous viewer, and null for no id`() {
    val wiki = createWikiAsAdmin()
    val page = wikiService.createWikiPage(wiki.id, "page", null)
    SecurityContextHolder.clearContext()

    val gqlPage = wikiFetcher.wikiPageById(toGlobalId(GqlWikiPage::class, page.id))

    assertThat(gqlPage).isEqualTo(
      GqlWikiPage(
        id = toGlobalId(GqlWikiPage::class, page.id),
        name = "page",
        content = "",
      )
    )
    assertThat(wikiFetcher.wikiPageById(null)).isNull()
  }

  @Test
  fun `wikis lists the newest wikis first`() {
    val olderWiki = createWikiAsAdmin()
    val newerWiki = createWikiAsAdmin()

    val connection = wikiFetcher.wikis(query = null, first = 2, after = null, last = null, before = null)

    assertThat(connection.edges.map { it.node.id }).containsExactly(
      toGlobalId(GqlWiki::class, newerWiki.id),
      toGlobalId(GqlWiki::class, olderWiki.id),
    )
  }

  @Test
  fun `a wiki's root folder resolves and its children load in display order`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)
    SecurityContextHolder.clearContext()

    val rootFolder = wikiFetcher.getRootFolderChildren(environmentWithSource(wiki.toGraphqlType()))!!
    val childrenByFolderId = folderIdToChildrenDataLoader.load(setOf(rootFolder.id))
      .toCompletableFuture()
      .get()

    assertThat(childrenByFolderId[rootFolder.id]).containsExactly(
      GqlWikiFolder(
        id = toGlobalId(GqlWikiFolder::class, folder.id),
        name = "folder",
      ),
      GqlWikiPage(
        id = toGlobalId(GqlWikiPage::class, page.id),
        name = "page",
        content = "",
      ),
    )
  }

  private fun createWikiAsAdmin(): Wiki {
    testUsers.logInAs(testUsers.createUser(role = Role.ADMIN))
    return wikiService.createWiki(generateWikiName())
  }

  private fun generateWikiName(): String {
    return "wiki-${UUID.randomUUID()}"
  }

  private fun environmentWithSource(source: Any): DgsDataFetchingEnvironment {
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .source(source)
      .build()
    return DgsDataFetchingEnvironment(environment, applicationContext)
  }
}
