package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.FakeEmbeddingModel
import com.caseymcguiredotcom.FakeObjectStorageService
import com.caseymcguiredotcom.TestAssets
import com.caseymcguiredotcom.TestPdfs
import com.caseymcguiredotcom.TestPdfs.PdfBookmark
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.schema.AssetStatus
import com.caseymcguiredotcom.ent.schema.TableOfContentsEntry
import com.caseymcguiredotcom.ent.schema.Role
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class AssetIngestionServiceIntegrationTest @Autowired constructor(
  private val assetIngestionService: AssetIngestionService,
  private val fakeObjectStorageService: FakeObjectStorageService,
  private val fakeEmbeddingModel: FakeEmbeddingModel,
  private val assetIngestionRecovery: AssetIngestionRecovery,
  private val testUsers: TestUsers,
  private val testAssets: TestAssets,
) : AbstractIntegrationTest() {

  @AfterEach
  fun restoreEmbeddingModel() {
    fakeEmbeddingModel.beforeResponding = {}
  }

  @Test
  fun `ingesting an uploaded PDF saves a chunk per passage and marks the asset ingested`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("The first page", "The second page"))

    assetIngestionService.ingest(asset.id)

    val chunks = testAssets.fetchChunksOf(asset)
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTED)
    assertThat(chunks.map { it.position }).containsExactly(0, 1)
    assertThat(chunks.map { it.pageNumber }).containsExactly(1, 2)
    assertThat(chunks.map { it.content }).containsExactly("The first page", "The second page")
  }

  @Test
  fun `each chunk is saved with the embedding of its own text`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("The first page", "The second page"))

    assetIngestionService.ingest(asset.id)

    val chunks = testAssets.fetchChunksOf(asset)
    assertThat(chunks[0].embedding.toFloatArray()).isEqualTo(fakeEmbeddingModel.embeddingOf("The first page"))
    assertThat(chunks[1].embedding.toFloatArray()).isEqualTo(fakeEmbeddingModel.embeddingOf("The second page"))
  }

  @Test
  fun `a PDF with no text is ingested with no chunks`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("", ""))

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTED)
    assertThat(testAssets.fetchChunksOf(asset)).isEmpty()
  }

  @Test
  fun `ingesting a PDF with an outline saves it as the document's table of contents`() {
    val asset = createUploadedAsset(
      textOfEachPage = listOf("Cover", "One", "One point one", "Two"),
      outline = listOf(
        PdfBookmark("Chapter 1", page = 2, children = listOf(PdfBookmark("Section 1.1", page = 3))),
        PdfBookmark("Chapter 2", page = 4),
      ),
    )

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findMetadataOf(asset)?.tableOfContents).containsExactly(
      TableOfContentsEntry(
        title = "Chapter 1",
        pageNumber = 2,
        children = listOf(TableOfContentsEntry(title = "Section 1.1", pageNumber = 3, children = emptyList())),
      ),
      TableOfContentsEntry(title = "Chapter 2", pageNumber = 4, children = emptyList()),
    )
  }

  @Test
  fun `ingesting a PDF without an outline saves an empty table of contents`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("The first page"))

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findMetadataOf(asset)?.tableOfContents).isEmpty()
  }

  @Test
  fun `a document has no table of contents before it is ingested`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("The first page"))

    assertThat(testAssets.findMetadataOf(asset)?.tableOfContents).isNull()
  }

  @Test
  fun `a failed ingestion saves no table of contents`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.UPLOADED)

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findMetadataOf(asset)?.tableOfContents).isNull()
  }

  @Test
  fun `ingestion fails when the file is not in storage`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.UPLOADED)

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTION_FAILED)
    assertThat(testAssets.fetchChunksOf(asset)).isEmpty()
  }

  @Test
  fun `ingestion fails when the file cannot be read as a PDF`() {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.UPLOADED)
    fakeObjectStorageService.storeContent(asset.storageKey, "These are only notes.".toByteArray())

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTION_FAILED)
    assertThat(testAssets.fetchChunksOf(asset)).isEmpty()
  }

  @ParameterizedTest
  @EnumSource(value = AssetStatus::class, names = ["UPLOADED"], mode = EnumSource.Mode.EXCLUDE)
  fun `an asset that is not waiting to be ingested is left as it is`(status: AssetStatus) {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), status)
    fakeObjectStorageService.storeContent(asset.storageKey, TestPdfs.buildPdf(listOf("Some text")))

    assetIngestionService.ingest(asset.id)

    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(status)
    assertThat(testAssets.fetchChunksOf(asset)).isEmpty()
  }

  @Test
  fun `an asset handed to two workers at once is ingested by only one of them`() {
    val text = "Text embedded once ${UUID.randomUUID()}"
    val asset = createUploadedAsset(textOfEachPage = listOf(text))
    val workers = Executors.newFixedThreadPool(2)

    val attempts = List(2) { workers.submit { assetIngestionService.ingest(asset.id) } }
    attempts.forEach { it.get(30, TimeUnit.SECONDS) }
    workers.shutdown()

    val batchesWithTheText = fakeEmbeddingModel.requestedBatches.filter { text in it }
    assertThat(batchesWithTheText).hasSize(1)
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTED)
    assertThat(testAssets.fetchChunksOf(asset)).hasSize(1)
  }

  @Test
  fun `an asset is not reset as abandoned while it is being ingested`() {
    val asset = createUploadedAsset(textOfEachPage = listOf("Some text"))
    val otherThread = Executors.newSingleThreadExecutor()
    var statusAfterResetDuringIngestion: AssetStatus? = null
    fakeEmbeddingModel.beforeResponding = {
      val resetAndReadStatus = otherThread.submit<AssetStatus?> {
        assetIngestionRecovery.resetIngestionsWithoutAWorker()
        testAssets.findAsset(asset)?.status
      }

      statusAfterResetDuringIngestion = resetAndReadStatus.get(30, TimeUnit.SECONDS)
    }

    assetIngestionService.ingest(asset.id)
    otherThread.shutdown()

    assertThat(statusAfterResetDuringIngestion).isEqualTo(AssetStatus.INGESTING)
    assertThat(testAssets.findAsset(asset)?.status).isEqualTo(AssetStatus.INGESTED)
  }

  @Test
  fun `ingesting an asset that does not exist does nothing`() {
    assetIngestionService.ingest(-1)
  }

  private fun createUploadedAsset(textOfEachPage: List<String>, outline: List<PdfBookmark> = emptyList()): Asset {
    val asset = testAssets.createAssetWithStatus(testUsers.createUser(role = Role.ADMIN), AssetStatus.UPLOADED)
    fakeObjectStorageService.storeContent(asset.storageKey, TestPdfs.buildPdf(textOfEachPage, outline))

    return asset
  }
}
