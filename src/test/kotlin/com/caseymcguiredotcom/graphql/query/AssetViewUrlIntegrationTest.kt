package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.netflix.graphql.dgs.DgsQueryExecutor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AssetViewUrlIntegrationTest @Autowired constructor(
  private val queryExecutor: DgsQueryExecutor,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @ParameterizedTest
  @EnumSource(AssetStatus::class, names = ["UPLOADED", "INGESTING", "INGESTED", "INGESTION_FAILED"])
  fun `an asset whose file is in storage has a view url for that file`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), status)

    assertThat(fetchViewUrl(asset))
      .isEqualTo("https://storage.test/download/${asset.storageBucket}/${asset.storageKey}")
  }

  @ParameterizedTest
  @EnumSource(AssetStatus::class, names = ["PENDING", "FAILED"])
  fun `an asset with no file in storage has no view url`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), status)

    assertThat(fetchViewUrl(asset)).isNull()
  }

  @Test
  fun `another user's asset is reported as not found, so no view url is given for it`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = null), AssetStatus.INGESTED)
    testUsers.logInAs(testUsers.createUser(role = null))

    val response: Map<String, Any?> = queryExecutor.executeAndExtractJsonPath(buildQuery(asset), "data.document")

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "DocumentNotFoundResponse",
        "userFacingErrorMessage" to "That asset could not be found.",
      )
    )
  }

  private fun fetchViewUrl(asset: Asset): String? {
    return queryExecutor.executeAndExtractJsonPath(buildQuery(asset), "data.document.document.viewUrl")
  }

  private fun buildQuery(asset: Asset): String {
    val assetId = globalIdCodec.encode(GqlAsset::class, asset.id)

    return """
      query {
        document(id: "$assetId") {
          __typename
          ... on SuccessfulDocumentResponse {
            document {
              viewUrl
            }
          }
          ... on DocumentNotFoundResponse {
            userFacingErrorMessage
          }
        }
      }
    """.trimIndent()
  }
}
