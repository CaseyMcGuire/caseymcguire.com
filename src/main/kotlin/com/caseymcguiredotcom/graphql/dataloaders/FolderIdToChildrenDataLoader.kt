package com.caseymcguiredotcom.graphql.dataloaders

import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiFolder
import com.caseymcguiredotcom.codegen.graphql.types.GqlWikiNode
import com.caseymcguiredotcom.config.DataLoaderConfig.Companion.DATA_LOADER_EXECUTOR
import com.caseymcguiredotcom.db.models.wiki.WikiGraphqlMapper
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.caseymcguiredotcom.services.WikiService
import com.netflix.graphql.dgs.DgsDataLoader
import org.dataloader.MappedBatchLoader
import org.springframework.beans.factory.annotation.Qualifier
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.concurrent.Executor

@DgsDataLoader
class FolderIdToChildrenDataLoader(
  private val wikiService: WikiService,
  private val globalIdCodec: GlobalIdCodec,
  private val wikiGraphqlMapper: WikiGraphqlMapper,
  @param:Qualifier(DATA_LOADER_EXECUTOR) private val executor: Executor
) : MappedBatchLoader<String, List<GqlWikiNode>> {
  override fun load(parentFolderIds: Set<String>): CompletionStage<Map<String, List<GqlWikiNode>>> {
    val encodedIdToIntId = parentFolderIds.associateWith { decodeFolderId(it) }
    return CompletableFuture.supplyAsync({
      val children = wikiService
        .getChildrenOfParentFolders(encodedIdToIntId.values.toSet())

      val encodedIdToNodes = mutableMapOf<String, List<GqlWikiNode>>()

      for (entry in encodedIdToIntId) {
        encodedIdToNodes[entry.key] = (children[entry.value] ?: emptyList()).map { wikiGraphqlMapper.toGqlWikiNode(it) }
      }

      encodedIdToNodes
    }, executor)
  }

  private fun decodeFolderId(folderId: String): Int {
    return globalIdCodec.decodeOrNull(folderId, GqlWikiFolder::class)
      ?: error("Attempting to convert invalid global ID: $folderId")
  }
}
