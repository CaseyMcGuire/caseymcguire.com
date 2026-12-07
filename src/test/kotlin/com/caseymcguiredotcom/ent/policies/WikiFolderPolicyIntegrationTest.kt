package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import entkt.postgres.PostgresDriver
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID
import javax.sql.DataSource

class WikiFolderPolicyIntegrationTest @Autowired constructor(
  dataSource: DataSource,
  wikiFolderPolicy: WikiFolderPolicy,
) : AbstractIntegrationTest() {

  private val client = EntClient(PostgresDriver(dataSource)) {
    policies { wikiFolders(wikiFolderPolicy) }
  }

  private val viewer = ViewerContext.privacyBypass_DANGEROUS("WikiFolderPolicyIntegrationTest")

  @Test
  fun `saves a root folder without a parent and another folder with one`() {
    val wiki = createWiki()

    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    assertThat(root.parentFolderId).isNull()
    assertThat(child.parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `rejects a folder that is not the root and has no parent`() {
    val wiki = createWiki()

    val result = client.wikiFolders.create(name = "orphan", displayOrder = "a", wikiId = wiki.id).save(viewer)

    assertRejectedForItsParent(result)
  }

  @Test
  fun `rejects a root folder that is created with a parent`() {
    val otherRoot = createRootFolder(createWiki())
    val wiki = createWiki()

    val result = client.wikiFolders.create(name = "root", displayOrder = "a", wikiId = wiki.id) {
      isRoot = true
      parentFolderId = otherRoot.id
    }.save(viewer)

    assertRejectedForItsParent(result)
  }

  @Test
  fun `rejects an update that gives the root folder a parent`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(root.id) { parentFolderId = child.id }.save(viewer)

    assertRejectedForItsParent(result)
    assertThat(findFolder(root.id).parentFolderId).isNull()
  }

  @Test
  fun `rejects an update that removes a folder's parent`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(child.id) { parentFolderId = null }.save(viewer)

    assertRejectedForItsParent(result)
    assertThat(findFolder(child.id).parentFolderId).isEqualTo(root.id)
  }

  private fun createWiki(): Wiki =
    client.wikis.create(name = "wiki-${UUID.randomUUID()}").saveAndLoad(viewer).getOrThrow()

  private fun createRootFolder(wiki: Wiki): WikiFolder =
    client.wikiFolders.create(name = "root", displayOrder = "a", wikiId = wiki.id) {
      isRoot = true
    }.saveAndLoad(viewer).getOrThrow()

  private fun createFolder(wiki: Wiki, parent: WikiFolder): WikiFolder =
    client.wikiFolders.create(name = "folder", displayOrder = "a", wikiId = wiki.id) {
      parentFolderId = parent.id
    }.saveAndLoad(viewer).getOrThrow()

  private fun findFolder(id: Int): WikiFolder =
    client.wikiFolders.findById(viewer, id).getOrThrow() ?: error("Folder $id not found")

  private fun assertRejectedForItsParent(result: MutationResult<Unit>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.field }).containsExactly("parentFolderId")
  }
}
