package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.codegen.graphql.types.FailedWikiResponse
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiNode
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiFolderResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiPageResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteWikiItem
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulMoveWikiItemResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulUpdateWikiPageContentResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulUpdateWikiPageNameResponse
import com.caseymcguiredotcom.codegen.graphql.types.WikiErrorCode
import com.caseymcguiredotcom.db.models.wiki.WikiGraphqlMapper
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.graphql.dataloaders.FolderIdToChildrenDataLoader
import com.caseymcguiredotcom.services.WikiService
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import entkt.runtime.privacy.ViewerContext
import graphql.schema.DataFetchingEnvironmentImpl
import org.dataloader.DataLoaderFactory
import org.dataloader.DataLoaderRegistry
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.security.core.context.SecurityContextHolder
import java.time.Instant
import java.util.UUID

class WikiFetcherIntegrationTest @Autowired constructor(
  private val wikiFetcher: WikiFetcher,
  private val globalIdCodec: GlobalIdCodec,
  private val wikiGraphqlMapper: WikiGraphqlMapper,
  private val folderIdToChildrenDataLoader: FolderIdToChildrenDataLoader,
  private val wikiService: WikiService,
  private val entClient: EntClient,
  private val applicationContext: ApplicationContext,
  private val testUsers: TestUsers,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

  @Test
  fun `wikiById returns the wiki with its creation date in Pacific time`() {
    val wiki = entClient.wikis
      .create(name = generateWikiName()) {
        createdAt = Instant.parse("2026-01-01T07:59:59Z")
      }
      .saveAndLoad(ViewerContext.privacyBypass_DANGEROUS("test wiki setup"))
      .getOrThrow()

    val gqlWiki = wikiFetcher.wikiById(globalIdCodec.encode(GqlWiki::class, wiki.id))

    assertThat(gqlWiki).isEqualTo(
      GqlWiki(
        id = globalIdCodec.encode(GqlWiki::class, wiki.id),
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

    val gqlPage = wikiFetcher.wikiPageById(globalIdCodec.encode(GqlWikiPage::class, page.id))

    assertThat(gqlPage).isEqualTo(
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, page.id),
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
      globalIdCodec.encode(GqlWiki::class, newerWiki.id),
      globalIdCodec.encode(GqlWiki::class, olderWiki.id),
    )
  }

  @Test
  fun `a wiki's root folder resolves and its children load in display order`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)
    SecurityContextHolder.clearContext()

    val rootFolder = wikiFetcher.getRootFolderChildren(environmentWithSource(wikiGraphqlMapper.toGraphqlType(wiki)))!!
    val childrenByFolderId = folderIdToChildrenDataLoader.load(setOf(rootFolder.id))
      .toCompletableFuture()
      .get()

    assertThat(childrenByFolderId[rootFolder.id]).containsExactly(
      GqlWikiFolder(
        id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        name = "folder",
      ),
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, page.id),
        name = "page",
        content = "",
      ),
    )
  }

  @Test
  fun `a folder's children load in display order`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val innerFolder = wikiService.createWikiFolder(wiki.id, "inner folder", folder.id)
    val page = wikiService.createWikiPage(wiki.id, "page", folder.id)
    SecurityContextHolder.clearContext()

    val children = fetchChildren(
      GqlWikiFolder(
        id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        name = "folder",
      )
    )

    assertThat(children).containsExactly(
      GqlWikiFolder(
        id = globalIdCodec.encode(GqlWikiFolder::class, innerFolder.id),
        name = "inner folder",
      ),
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, page.id),
        name = "page",
        content = "",
      ),
    )
  }

  @Test
  fun `createWiki returns the new wiki to an admin`() {
    testUsers.logInAsAdmin()
    val name = generateWikiName()

    val response = wikiFetcher.createWiki(name)

    assertThat((response as SuccessfulCreateWikiResponse).wiki.name).isEqualTo(name)
  }

  @Test
  fun `createWiki tells an anonymous viewer they are not signed in`() {
    val response = wikiFetcher.createWiki(generateWikiName())

    assertThat(response).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.NOT_AUTHENTICATED,
        userFacingErrorMessage = "User not logged in",
      )
    )
  }

  @Test
  fun `createWiki refuses a user who is not an admin`() {
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = wikiFetcher.createWiki(generateWikiName())

    assertThat(response).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.PERMISSION_DENIED,
        userFacingErrorMessage = "Admin access required",
      )
    )
  }

  @Test
  fun `createWiki reports a name that is taken as a validation error`() {
    val wiki = createWikiAsAdmin()

    val response = wikiFetcher.createWiki(wiki.name)

    assertThat(response).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = "Wiki with name \"${wiki.name}\" already exists",
      )
    )
  }

  @Test
  fun `creating a page or a folder under another wiki's folder is a validation error`() {
    val wiki = createWikiAsAdmin()
    val otherWikisFolder = testWikis.createRootFolder(testWikis.createWiki())
    val expectedResponse = FailedWikiResponse(
      errorCode = WikiErrorCode.VALIDATION_ERROR,
      userFacingErrorMessage = "Folder ${otherWikisFolder.id} does not belong to wiki ${wiki.id}",
    )

    val pageResponse = wikiFetcher.createWikiPage(
      pageName = "page",
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      folderId = globalIdCodec.encode(GqlWikiFolder::class, otherWikisFolder.id),
    )
    val folderResponse = wikiFetcher.createWikiFolder(
      folderName = "folder",
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      folderId = otherWikisFolder.id.toString(),
    )

    assertThat(pageResponse).isEqualTo(expectedResponse)
    assertThat(folderResponse).isEqualTo(expectedResponse)
  }

  @Test
  fun `createWikiPage creates a page in the given folder and returns it with its wiki`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)

    val response = wikiFetcher.createWikiPage(
      pageName = "page",
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      folderId = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
    )

    val createdPage = testWikis.fetchPagesIn(folder).single()
    assertThat((response as SuccessfulCreateWikiPageResponse).wikiPage).isEqualTo(
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, createdPage.id),
        name = "page",
        content = "",
      )
    )
    assertThat(response.wiki.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
  }

  @Test
  fun `createWikiFolder creates a folder at the top of the wiki and returns it with its wiki`() {
    val wiki = createWikiAsAdmin()
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id)!!

    val response = wikiFetcher.createWikiFolder(
      folderName = "folder",
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      folderId = null,
    )

    val createdFolder = checkNotNull((response as SuccessfulCreateWikiFolderResponse).wikiFolder)
    assertThat(createdFolder.name).isEqualTo("folder")
    assertThat(testWikis.findFolder(globalIdCodec.decodeOrNull(createdFolder.id, GqlWikiFolder::class)!!)?.parentFolderId).isEqualTo(rootFolder.id)
    assertThat(response.wiki.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
  }

  @Test
  fun `updateWikiPageContent and updateWikiPageOrFolderName return what they changed`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)

    val contentResponse = wikiFetcher.updateWikiPageContent(
      pageId = globalIdCodec.encode(GqlWikiPage::class, page.id),
      name = "edited page",
      content = "edited content",
    )
    val folderNameResponse = wikiFetcher.updateWikiPageOrFolderName(
      id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      name = "renamed folder",
    )

    assertThat((contentResponse as SuccessfulUpdateWikiPageContentResponse).wikiPage).isEqualTo(
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, page.id),
        name = "edited page",
        content = "edited content",
      )
    )
    assertThat((folderNameResponse as SuccessfulUpdateWikiPageNameResponse).wikiNode).isEqualTo(
      GqlWikiFolder(
        id = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
        name = "renamed folder",
      )
    )
  }

  @Test
  fun `updateWikiPageOrFolderName renames a page and returns it with its wiki`() {
    val wiki = createWikiAsAdmin()
    val page = wikiService.createWikiPage(wiki.id, "page", null)

    val response = wikiFetcher.updateWikiPageOrFolderName(
      id = globalIdCodec.encode(GqlWikiPage::class, page.id),
      name = "renamed page",
    )

    assertThat((response as SuccessfulUpdateWikiPageNameResponse).wikiNode).isEqualTo(
      GqlWikiPage(
        id = globalIdCodec.encode(GqlWikiPage::class, page.id),
        name = "renamed page",
        content = "",
      )
    )
    assertThat(response.wiki.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
  }

  @Test
  fun `deleteWikiItem deletes a page and returns its wiki`() {
    val wiki = createWikiAsAdmin()
    val page = wikiService.createWikiPage(wiki.id, "page", null)

    val response = wikiFetcher.deleteWikiItem(globalIdCodec.encode(GqlWikiPage::class, page.id))

    assertThat((response as SuccessfulDeleteWikiItem).wiki?.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
    assertThat(testWikis.findPage(page.id)).isNull()
  }

  @Test
  fun `deleteWikiItem deletes an empty folder and returns its wiki`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)

    val response = wikiFetcher.deleteWikiItem(globalIdCodec.encode(GqlWikiFolder::class, folder.id))

    assertThat((response as SuccessfulDeleteWikiItem).wiki?.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `deleteWikiItem reports the root folder and a folder with contents as validation errors`() {
    val wiki = createWikiAsAdmin()
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id)!!
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    wikiService.createWikiPage(wiki.id, "page", folder.id)

    val rootResponse = wikiFetcher.deleteWikiItem(globalIdCodec.encode(GqlWikiFolder::class, rootFolder.id))
    val folderResponse = wikiFetcher.deleteWikiItem(globalIdCodec.encode(GqlWikiFolder::class, folder.id))

    assertThat(rootResponse).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = "A wiki's root folder cannot be deleted",
      )
    )
    assertThat(folderResponse).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = "A folder that still has pages or folders in it cannot be deleted",
      )
    )
  }

  @Test
  fun `moveWikiItem moves a page and a folder and returns the wiki`() {
    val wiki = createWikiAsAdmin()
    val destinationFolder = wikiService.createWikiFolder(wiki.id, "destination", null)
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)

    val pageResponse = wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiPage::class, page.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, destinationFolder.id),
      beforeSiblingId = null,
    )
    val folderResponse = wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, destinationFolder.id),
      beforeSiblingId = null,
    )

    assertThat((pageResponse as SuccessfulMoveWikiItemResponse).wiki?.id).isEqualTo(globalIdCodec.encode(GqlWiki::class, wiki.id))
    assertThat(folderResponse).isInstanceOf(SuccessfulMoveWikiItemResponse::class.java)
    assertThat(testWikis.findPage(page.id)?.parentFolderId).isEqualTo(destinationFolder.id)
    assertThat(testWikis.findFolder(folder.id)?.parentFolderId).isEqualTo(destinationFolder.id)
  }

  @Test
  fun `moveWikiItem puts an item directly after beforeSiblingId, and first when there is none`() {
    val wiki = createWikiAsAdmin()
    val rootFolder = wikiService.getRootFolderByWikiId(wiki.id)!!
    val firstPage = wikiService.createWikiPage(wiki.id, "first", null)
    val secondPage = wikiService.createWikiPage(wiki.id, "second", null)
    val thirdPage = wikiService.createWikiPage(wiki.id, "third", null)

    // A beforeSiblingId puts the item directly after that sibling: third goes after first.
    wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiPage::class, thirdPage.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, rootFolder.id),
      beforeSiblingId = globalIdCodec.encode(GqlWikiPage::class, firstPage.id),
    )
    assertThat(wikiService.getChildrenOfRootFolder(wiki.id).map { it.id })
      .containsExactly(firstPage.id, thirdPage.id, secondPage.id)

    // No beforeSiblingId puts the item first in its folder: second goes to the front.
    wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiPage::class, secondPage.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, rootFolder.id),
      beforeSiblingId = null,
    )
    assertThat(wikiService.getChildrenOfRootFolder(wiki.id).map { it.id })
      .containsExactly(secondPage.id, firstPage.id, thirdPage.id)
  }

  @Test
  fun `moveWikiItem reports a folder moved into itself as a validation error`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)

    val response = wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      beforeSiblingId = null,
    )

    assertThat(response).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.VALIDATION_ERROR,
        userFacingErrorMessage = "A folder cannot be moved into itself or into a folder inside it",
      )
    )
  }

  @Test
  fun `moveWikiItem refuses a user who is not an admin`() {
    val wiki = createWikiAsAdmin()
    val folder = wikiService.createWikiFolder(wiki.id, "folder", null)
    val page = wikiService.createWikiPage(wiki.id, "page", null)
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = wikiFetcher.moveWikiItem(
      wikiId = globalIdCodec.encode(GqlWiki::class, wiki.id),
      itemId = globalIdCodec.encode(GqlWikiPage::class, page.id),
      destinationParentFolderId = globalIdCodec.encode(GqlWikiFolder::class, folder.id),
      beforeSiblingId = null,
    )

    assertThat(response).isEqualTo(
      FailedWikiResponse(
        errorCode = WikiErrorCode.PERMISSION_DENIED,
        userFacingErrorMessage = "Admin access required",
      )
    )
  }

  private fun createWikiAsAdmin(): Wiki {
    testUsers.logInAsAdmin()
    return wikiService.createWiki(generateWikiName())
  }

  private fun generateWikiName(): String {
    return "wiki-${UUID.randomUUID()}"
  }

  private fun fetchChildren(folder: GqlWikiFolder): List<GqlWikiNode> {
    val dataLoaders = DataLoaderRegistry()
    dataLoaders.register(
      FolderIdToChildrenDataLoader::class.java.simpleName,
      DataLoaderFactory.newMappedDataLoader(folderIdToChildrenDataLoader),
    )
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .source(folder)
      .dataLoaderRegistry(dataLoaders)
      .build()

    val children = wikiFetcher.getWikiFolderChildren(DgsDataFetchingEnvironment(environment, applicationContext))
    dataLoaders.dispatchAll()

    return children.get()
  }

  private fun environmentWithSource(source: Any): DgsDataFetchingEnvironment {
    val environment = DataFetchingEnvironmentImpl.newDataFetchingEnvironment()
      .source(source)
      .build()
    return DgsDataFetchingEnvironment(environment, applicationContext)
  }
}
