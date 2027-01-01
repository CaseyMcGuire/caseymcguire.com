package com.caseymcguiredotcom.graphql.query

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.Role
import com.caseymcguiredotcom.graphql.GlobalIdCodec
import com.netflix.graphql.dgs.DgsQueryExecutor
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired
import com.caseymcguiredotcom.codegen.graphql.types.Asset as GqlAsset

class DocumentUpdateIntegrationTest @Autowired constructor(
  private val queryExecutor: DgsQueryExecutor,
  private val globalIdCodec: GlobalIdCodec,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {
  companion object {
    private val UPDATE_ASSET = """
      mutation UpdateDocument(${'$'}input: UpdateDocumentInput!) {
        updateDocument(input: ${'$'}input) {
          __typename
          ... on SuccessfulUpdateDocument {
            document {
              id
              displayName
              fileName
            }
          }
          ... on FailedUpdateDocument {
            reason
            invalidField
            userFacingErrorMessage
          }
        }
      }
    """.trimIndent()
  }

  @Test
  fun `a patch that sets the display name changes it and keeps the file name`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Zero to One")))

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "SuccessfulUpdateDocument",
        "document" to mapOf(
          "id" to encodeId(asset),
          "displayName" to "Zero to One",
          "fileName" to "report.pdf",
        ),
      )
    )
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Zero to One")
    assertThat(testAssets.findAsset(asset)?.fileName).isEqualTo("report.pdf")
  }

  @Test
  fun `spaces around the new display name are removed`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    updateDocument(encodeId(asset), listOf(setDisplayName("  Zero to One \n")))

    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Zero to One")
  }

  @Test
  fun `an update with no patches succeeds and changes nothing`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), emptyList())

    assertThat(response["__typename"]).isEqualTo("SuccessfulUpdateDocument")
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `two patches to the same field are refused and neither is applied`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("First"), setDisplayName("Second")))

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "FailedUpdateDocument",
        "reason" to "INVALID_INPUT",
        "invalidField" to null,
        "userFacingErrorMessage" to "A field can be changed only once in a save",
      )
    )
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `a patch that names no change is refused by the schema`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val result = queryExecutor.execute(
      UPDATE_ASSET,
      mapOf("input" to mapOf("assetId" to encodeId(asset), "patches" to listOf(emptyMap<String, Any?>()))),
    )

    assertThat(result.errors).isNotEmpty()
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @ParameterizedTest
  @EnumSource(AssetStatus::class)
  fun `an asset can be updated in any status`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(testUsers.logInAsAdmin(), status)

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Renamed")))

    assertThat(response["__typename"]).isEqualTo("SuccessfulUpdateDocument")
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Renamed")
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(status)
  }

  @Test
  fun `a user who is not an admin can update their own asset`() {
    val owner = testUsers.createUser(role = null)
    val asset = testAssets.createPendingAsset(owner)
    testUsers.logInAs(owner)

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Renamed")))

    assertThat(response["__typename"]).isEqualTo("SuccessfulUpdateDocument")
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Renamed")
  }

  @Test
  fun `an admin can update another user's asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = null))
    testUsers.logInAsAdmin()

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Renamed")))

    assertThat(response["__typename"]).isEqualTo("SuccessfulUpdateDocument")
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("Renamed")
  }

  @Test
  fun `a blank display name is refused, naming the field, and the asset keeps its name`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("   ")))

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "FailedUpdateDocument",
        "reason" to "INVALID_INPUT",
        "invalidField" to "displayName",
        "userFacingErrorMessage" to "A document needs a display name",
      )
    )
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `a display name longer than 255 characters is refused`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("a".repeat(256))))

    assertThat(response["reason"]).isEqualTo("INVALID_INPUT")
    assertThat(response["invalidField"]).isEqualTo("displayName")
    assertThat(response["userFacingErrorMessage"]).isEqualTo("A document's display name can be at most 255 characters")
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `a display name of exactly 255 characters is accepted`() {
    val asset = testAssets.createPendingAsset(testUsers.logInAsAdmin())

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("a".repeat(255))))

    assertThat(response["__typename"]).isEqualTo("SuccessfulUpdateDocument")
  }

  @Test
  fun `another user's asset is reported as not found and keeps its name`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))
    testUsers.logInAs(testUsers.createUser(role = null))

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Renamed")))

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "FailedUpdateDocument",
        "reason" to "ASSET_NOT_FOUND",
        "invalidField" to null,
        "userFacingErrorMessage" to "That asset could not be found.",
      )
    )
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  @Test
  fun `an id that is not an asset's is reported as not found`() {
    testUsers.logInAsAdmin()

    val response = updateDocument("not-an-asset-id", listOf(setDisplayName("Renamed")))

    assertThat(response["reason"]).isEqualTo("ASSET_NOT_FOUND")
  }

  @Test
  fun `a viewer who is not logged in cannot update an asset`() {
    val asset = testAssets.createPendingAsset(testUsers.createUser(role = Role.ADMIN))

    val response = updateDocument(encodeId(asset), listOf(setDisplayName("Renamed")))

    assertThat(response).isEqualTo(
      mapOf(
        "__typename" to "FailedUpdateDocument",
        "reason" to "NOT_AUTHENTICATED",
        "invalidField" to null,
        "userFacingErrorMessage" to "You're not logged in. Please log in and try again.",
      )
    )
    assertThat(testAssets.fetchDisplayNameOf(asset)).isEqualTo("report.pdf")
  }

  private fun encodeId(asset: Asset): String {
    return globalIdCodec.encode(GqlAsset::class, asset.id)
  }

  private fun setDisplayName(displayName: String): Map<String, Any?> {
    return mapOf("setDisplayName" to displayName)
  }

  private fun updateDocument(assetId: String, patches: List<Map<String, Any?>>): Map<String, Any?> {
    return queryExecutor.executeAndExtractJsonPath(
      UPDATE_ASSET,
      "data.updateDocument",
      mapOf("input" to mapOf("assetId" to assetId, "patches" to patches)),
    )
  }
}
