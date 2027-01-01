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
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class AssetSearchableTextIntegrationTest @Autowired constructor(
  private val queryExecutor: DgsQueryExecutor,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @Test
  fun `an ingested asset with chunks has searchable text`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)
    testAssets.createChunk(asset)

    assertThat(fetchHasSearchableText(asset)).isEqualTo(true)
  }

  @Test
  fun `an ingested asset with no chunks has no searchable text`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.INGESTED)

    assertThat(fetchHasSearchableText(asset)).isEqualTo(false)
  }

  @Test
  fun `whether an asset has searchable text is unknown until it is ingested`() {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), AssetStatus.UPLOADED)

    assertThat(fetchHasSearchableText(asset)).isNull()
  }

  private fun fetchHasSearchableText(asset: Asset): Boolean? {
    val assetId = globalIdCodec.encode(GqlAsset::class, asset.id)

    return queryExecutor.executeAndExtractJsonPath(
      """
      query {
        document(id: "$assetId") {
          ... on SuccessfulDocumentResponse {
            document {
              hasSearchableText
            }
          }
        }
      }
      """.trimIndent(),
      "data.document.document.hasSearchableText",
    )
  }
}
