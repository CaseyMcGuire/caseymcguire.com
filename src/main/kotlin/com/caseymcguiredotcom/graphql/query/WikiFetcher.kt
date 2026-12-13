package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.codegen.graphql.DgsConstants
import com.caseymcguiredotcom.codegen.graphql.types.CreateWikiFolderResponse
import com.caseymcguiredotcom.codegen.graphql.types.CreateWikiPageResponse
import com.caseymcguiredotcom.codegen.graphql.types.CreateWikiResponse
import com.caseymcguiredotcom.codegen.graphql.types.DeleteWikiItemResponse
import com.caseymcguiredotcom.codegen.graphql.types.FailedWikiResponse
import com.caseymcguiredotcom.codegen.graphql.types.GqlWiki
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiNode
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiPage
import com.caseymcguiredotcom.codegen.graphql.types.MoveWikiItemResponse
import com.caseymcguiredotcom.codegen.graphql.types.PageInfo
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiFolderResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiPageResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulCreateWikiResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulDeleteWikiItem
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulMoveWikiItemResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulUpdateWikiPageContentResponse
import com.caseymcguiredotcom.codegen.graphql.types.SuccessfulUpdateWikiPageNameResponse
import com.caseymcguiredotcom.codegen.graphql.types.UpdateWikiPageOrFolderNameResponse
import com.caseymcguiredotcom.codegen.graphql.types.UpdateWikiPageResponse
import com.caseymcguiredotcom.codegen.graphql.types.WikiConnection
import com.caseymcguiredotcom.codegen.graphql.types.WikiEdge
import com.caseymcguiredotcom.codegen.graphql.types.WikiErrorCode
import com.caseymcguiredotcom.db.models.wiki.WikiGraphqlMapper
import com.caseymcguiredotcom.db.models.wiki.WikiNodeType
import com.caseymcguiredotcom.db.models.wiki.WikiPlacement
import com.caseymcguiredotcom.db.models.wiki.toWikiNode
import com.caseymcguiredotcom.graphql.GlobalId
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.graphql.dataloaders.FolderIdToChildrenDataLoader
import com.caseymcguiredotcom.lib.exceptions.DuplicateEntityException
import com.caseymcguiredotcom.lib.exceptions.InvalidInputException
import com.caseymcguiredotcom.lib.exceptions.PermissionDeniedException
import com.caseymcguiredotcom.lib.exceptions.UserNotLoggedInException
import com.caseymcguiredotcom.services.WikiService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsData
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument
import org.slf4j.LoggerFactory
import java.util.Base64.getDecoder
import java.util.concurrent.CompletableFuture

@DgsComponent
class WikiFetcher(
  private val wikiService: WikiService,
  private val globalIdCodec: GlobalIdCodec,
  private val wikiGraphqlMapper: WikiGraphqlMapper,
) {

  private val log = LoggerFactory.getLogger(WikiFetcher::class.java)

  @DgsQuery
  fun wikiById(
    @InputArgument id: String
  ): GqlWiki? {
      val intId = id.idToIntOrThrow("Invalid Wiki ID: $id")
      return wikiService.getWikiById(intId)?.let { wikiGraphqlMapper.toGraphqlType(it) }
  }

  @DgsQuery
  fun wikiPageById(
    @InputArgument id: String?
  ): GqlWikiPage? {
    if (id == null) {
      return null
    }
    return wikiService.getWikiPageById(
      id.idToIntOrThrow("[wikiPageById] Invalid ID: $id")
    )?.let { wikiGraphqlMapper.toGraphqlType(it) }

  }

  @DgsMutation
  fun createWiki(
    @InputArgument name: String
  ): CreateWikiResponse {
    return try {
      SuccessfulCreateWikiResponse(
        wikiGraphqlMapper.toGraphqlType(wikiService.createWiki(name))
      )
    } catch (e: Exception) {
      return e.toWikiResponse()
    }
  }

  @DgsMutation
  fun updateWikiPageContent(
    @InputArgument pageId: String,
    @InputArgument name: String,
    @InputArgument content: String
  ): UpdateWikiPageResponse {
    return try {
      return SuccessfulUpdateWikiPageContentResponse(
        wikiGraphqlMapper.toGraphqlType(
          wikiService.updateWikiPage(
            pageId.idToIntOrThrow("pageId $pageId is not a valid ID"),
            name,
            content
          )
        )
      )
    } catch (e: Exception) {
      log.error("Failed to update wiki page content", e)
      e.toWikiResponse()
    }
  }

  @DgsMutation
  fun updateWikiPageOrFolderName(
    @InputArgument id: String,
    @InputArgument name: String
  ): UpdateWikiPageOrFolderNameResponse {
    return try {
      val globalId = globalIdCodec.parseOrNull(id)
        ?: throw IllegalArgumentException("Invalid Global ID: $id")
      val node = when (globalId.type) {
        GqlWikiFolder::class.simpleName -> wikiService.updateWikiFolderName(
          globalId.id.toInt(),
          name
        ).toWikiNode()

        GqlWikiPage::class.simpleName -> wikiService.updateWikiPageName(
          globalId.id.toInt(),
          name
        ).toWikiNode()

        else -> throw IllegalArgumentException("Invalid ID: ${globalId}")
      }
      return SuccessfulUpdateWikiPageNameResponse(
        wikiNode = wikiGraphqlMapper.toGqlWikiNode(node),
        wiki = wikiService.getWikiById(node.wikiId)?.let { wikiGraphqlMapper.toGraphqlType(it) }
          ?: error(
            "Wiki not found for ID: ${globalId.id}"
          )
      )
    } catch (e: Exception) {
      log.error("Failed to update wiki page content", e)
      e.toWikiResponse()
    }
  }

  @DgsData(parentType = DgsConstants.GQLWIKIFOLDER.TYPE_NAME, field = DgsConstants.GQLWIKIFOLDER.Children)
  fun getWikiFolderChildren(dfe: DgsDataFetchingEnvironment): CompletableFuture<List<GqlWikiNode>> {
    val folder = dfe.getSource<GqlWikiFolder>() ?: error("Missing parent GqlWikiFolder")
    val dataLoader = dfe.getDataLoader<String, List<GqlWikiNode>>(FolderIdToChildrenDataLoader::class.java)
    return dataLoader.load(folder.id)
  }

  @DgsData(parentType = DgsConstants.GQLWIKI.TYPE_NAME, field = DgsConstants.GQLWIKI.RootFolder)
  fun getRootFolderChildren(dfe: DgsDataFetchingEnvironment): GqlWikiFolder? {
    val wiki = dfe.getSource<GqlWiki>() ?: error("Missing parent GqlWiki")
    val wikiId = globalIdCodec.decodeOrNull(wiki.id, GqlWiki::class)
      ?: error("Attempting to convert invalid global ID: ${wiki.id}")

    return wikiService.getRootFolderByWikiId(wikiId)?.let { wikiGraphqlMapper.toGraphqlType(it) }
  }

  @DgsMutation
  fun createWikiPage(
    @InputArgument pageName: String,
    @InputArgument wikiId: String,
    @InputArgument folderId: String?
  ): CreateWikiPageResponse {
    return try {
      val internalWikiId = wikiId.idToIntOrThrow("wikiId $wikiId is not a valid ID")
      SuccessfulCreateWikiPageResponse(
        wikiPage = wikiGraphqlMapper.toGraphqlType(
          wikiService.createWikiPage(
            internalWikiId,
            pageName,
            folderId?.idToIntOrThrow("folderId $folderId is not a valid ID")
          )
        ),
        wiki = wikiService.getWikiById(internalWikiId)?.let { wikiGraphqlMapper.toGraphqlType(it) }
          ?: error("Wiki not found")
      )
    } catch (e: Exception) {
      e.toWikiResponse()
    }
  }

  @DgsMutation
  fun createWikiFolder(
    @InputArgument folderName: String,
    @InputArgument wikiId: String,
    @InputArgument folderId: String?
  ): CreateWikiFolderResponse {
    return try {
      val internalWikiId = wikiId.idToIntOrThrow("wikiId $wikiId is not a valid ID")
      SuccessfulCreateWikiFolderResponse(
        wikiFolder = wikiGraphqlMapper.toGraphqlType(
          wikiService.createWikiFolder(
            internalWikiId,
            folderName,
            folderId?.let {
              it.toIntOrNull() ?: throw InvalidInputException("folderId $it is not a valid ID")
            }
          )
        ),
        wiki = wikiService.getWikiById(internalWikiId)?.let { wikiGraphqlMapper.toGraphqlType(it) }
          ?: error("Wiki not found")
      )
    } catch (e: Exception) {
      e.toWikiResponse()
    }
  }

  @DgsMutation
  fun moveWikiItem(
    @InputArgument wikiId: String,
    @InputArgument itemId: String,
    @InputArgument destinationParentFolderId: String,
    @InputArgument beforeSiblingId: String?,
    @InputArgument afterSiblingId: String?
  ): MoveWikiItemResponse {
    return try {
      val globalId = parseWikiItemId(itemId)
      val wikiIntId = wikiId.idToIntOrThrow("wikiId $wikiId is not a valid ID")
      val itemIntId = itemId.idToIntOrThrow("pageId $itemId is not a valid ID")
      val destinationIntParentFolderId = destinationParentFolderId.idToIntOrThrow("folderId $destinationParentFolderId is not a valid ID")
      val placement = toWikiPlacement(beforeSiblingId)
      when (globalId.type) {
        WikiNodeType.PAGE -> {
          wikiService.movePage(
            wikiIntId,
            itemIntId,
            destinationIntParentFolderId,
            placement
          )
        }
        WikiNodeType.FOLDER -> {
          wikiService.moveFolder(
            wikiIntId,
            itemIntId,
            destinationIntParentFolderId,
            placement
          )
        }
      }

      SuccessfulMoveWikiItemResponse(
        wikiService.getWikiById(wikiIntId)?.let { wikiGraphqlMapper.toGraphqlType(it) },
      )
    } catch (e: Exception) {
      e.toWikiResponse()
    }
  }

  @DgsMutation
  fun deleteWikiItem(
    itemId: String
  ): DeleteWikiItemResponse {
    return try {
      val globalId = parseWikiItemId(itemId)
      val wikiId = when (globalId.type) {
        WikiNodeType.PAGE -> {
          val page = wikiService.getWikiPageById(globalId.id)
            ?: error("Page not found for ID: $itemId")
          wikiService.deletePage(globalId.id)
          page.wikiId
        }
        WikiNodeType.FOLDER -> {
          val folder = wikiService.getFolderById(globalId.id)
            ?: error("Folder not found for ID: $itemId")
          wikiService.deleteFolder(globalId.id)
          folder.wikiId
        }
      }
      return SuccessfulDeleteWikiItem(
        wikiService.getWikiById(wikiId)?.let { wikiGraphqlMapper.toGraphqlType(it) },
      )
    } catch (e: Exception) {
      e.toWikiResponse()
    }
  }

  @DgsQuery
  fun wikis(
    query: String?,
    first: Int?,
    after: String?,
    last: Int?,
    before: String?
  ): WikiConnection {
    val wikis = wikiService.getWikis(null, first ?: 10)
    return WikiConnection(
      edges = wikis.map {
        WikiEdge(
          cursor = "",
          node = wikiGraphqlMapper.toGraphqlType(it)
        )
      },
      pageInfo = PageInfo(
        hasNextPage = false,
        hasPreviousPage = false
      )
    )
  }

  // The item goes directly after beforeSiblingId, or first in its folder when there is none.
  // The service finds the item on the other side itself, so afterSiblingId is not read.
  private fun toWikiPlacement(beforeSiblingId: String?): WikiPlacement {
    if (beforeSiblingId == null) {
      return WikiPlacement.First
    }

    return WikiPlacement.After(parseWikiItemId(beforeSiblingId))
  }

  fun String.idToIntOrThrow(msg: String): Int {
    return globalIdCodec.parseOrNull(this)?.id?.toIntOrNull() ?: throw InvalidInputException(msg)
  }

  private fun parseWikiItemId(itemId: String): WikiGlobalId {
    return globalIdCodec.parseOrNull(itemId)?.let { WikiGlobalId.fromGlobalIdOrNull(it) }
      ?: throw IllegalArgumentException("Invalid Global ID: $itemId")
  }

  private fun Exception.toWikiResponse(): FailedWikiResponse {
    return when (this) {
      is PermissionDeniedException ->
        FailedWikiResponse(
          WikiErrorCode.PERMISSION_DENIED,
          this.message ?: "Unknown error"
        )

      is UserNotLoggedInException ->
        FailedWikiResponse(
          WikiErrorCode.NOT_AUTHENTICATED,
          this.message ?: "Unknown error"
        )

      is InvalidInputException ->
        FailedWikiResponse(
          WikiErrorCode.VALIDATION_ERROR,
          this.message ?: "Unknown error"
        )
      is DuplicateEntityException ->
        FailedWikiResponse(
          WikiErrorCode.VALIDATION_ERROR,
          this.message ?: "Unknown error. Please try again later."
        )

      else -> throw this
    }
  }
}

data class WikiGlobalId(val type: WikiNodeType, val id: Int) {
  companion object {
    // Null when the global id is not a page's or a folder's.
    fun fromGlobalIdOrNull(globalId: GlobalId): WikiGlobalId? {
      val id = globalId.id.toIntOrNull()
        ?: return null

      return when (globalId.type) {
        GqlWikiFolder::class.simpleName -> WikiGlobalId(WikiNodeType.FOLDER, id)
        GqlWikiPage::class.simpleName -> WikiGlobalId(WikiNodeType.PAGE, id)
        else -> null
      }
    }
  }
}
