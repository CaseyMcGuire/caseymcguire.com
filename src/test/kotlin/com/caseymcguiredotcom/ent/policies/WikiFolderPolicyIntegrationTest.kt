package com.caseymcguiredotcom.ent.policies

import com.caseymcguiredotcom.AbstractIntegrationTest
import com.caseymcguiredotcom.TestUsers
import com.caseymcguiredotcom.TestWikis
import com.caseymcguiredotcom.assertRejectedForField
import com.caseymcguiredotcom.assertWriteDenied
import com.caseymcguiredotcom.ent.EntClient
import com.caseymcguiredotcom.ent.Wiki
import com.caseymcguiredotcom.ent.WikiFolder
import com.caseymcguiredotcom.ent.schema.Role
import entkt.runtime.privacy.ViewerContext
import entkt.runtime.result.EntValidationException
import entkt.runtime.result.MutationResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID

class WikiFolderPolicyIntegrationTest @Autowired constructor(
  private val client: EntClient,
  private val testUsers: TestUsers,
  private val testWikis: TestWikis,
) : AbstractIntegrationTest() {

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

    assertRejectedForField(result, "parentFolderId")
  }

  @Test
  fun `rejects a root folder that is created with a parent`() {
    val wiki = createWiki()
    val existingRoot = createRootFolder(wiki)

    val result = client.wikiFolders.create(name = "root", displayOrder = "a", wikiId = wiki.id) {
      isRoot = true
      parentFolderId = existingRoot.id
    }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
  }

  @Test
  fun `rejects an update that gives the root folder a parent`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(root.id) { parentFolderId = child.id }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
    assertThat(findFolder(root.id).parentFolderId).isNull()
  }

  @Test
  fun `rejects an update that removes a folder's parent`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(child.id) { parentFolderId = null }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
    assertThat(findFolder(child.id).parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `an admin can create, rename and delete a folder`() {
    val adminContext = testUsers.viewerContextFor(testUsers.createUser(role = Role.ADMIN))
    val wiki = createWiki()
    val root = createRootFolder(wiki)

    val folder = client.wikiFolders
      .create(name = "folder", displayOrder = "a", wikiId = wiki.id) {
        parentFolderId = root.id
      }
      .saveAndLoad(adminContext)
      .getOrThrow()
    val renamedFolder = client.wikiFolders
      .update(folder.id) {
        name = "renamed"
      }
      .saveAndLoad(adminContext)
      .getOrThrow()
    val wasDeleted = client.wikiFolders.deleteById(adminContext, folder.id).getOrThrow()

    assertThat(renamedFolder.name).isEqualTo("renamed")
    assertThat(wasDeleted).isTrue()
    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `the AI agent can create, rename and delete a folder`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)

    val folder = client.wikiFolders
      .create(name = "folder", displayOrder = "a", wikiId = wiki.id) {
        parentFolderId = root.id
      }
      .saveAndLoad(testUsers.aiAgentViewerContext)
      .getOrThrow()
    val renamedFolder = client.wikiFolders
      .update(folder.id) {
        name = "renamed"
      }
      .saveAndLoad(testUsers.aiAgentViewerContext)
      .getOrThrow()
    val wasDeleted = client.wikiFolders.deleteById(testUsers.aiAgentViewerContext, folder.id).getOrThrow()

    assertThat(renamedFolder.name).isEqualTo("renamed")
    assertThat(wasDeleted).isTrue()
    assertThat(testWikis.findFolder(folder.id)).isNull()
  }

  @Test
  fun `a user who is not an admin cannot create, rename or delete a folder`() {
    val userContext = testUsers.viewerContextFor(testUsers.createUser(role = null))
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val folder = createFolder(wiki, parent = root)

    val createResult = client.wikiFolders
      .create(name = "folder", displayOrder = "b", wikiId = wiki.id) {
        parentFolderId = root.id
      }
      .save(userContext)
    val renameResult = client.wikiFolders
      .update(folder.id) {
        name = "renamed"
      }
      .save(userContext)
    val deleteResult = client.wikiFolders.deleteById(userContext, folder.id)

    assertWriteDenied(createResult)
    assertWriteDenied(renameResult)
    assertWriteDenied(deleteResult)
    assertThat(findFolder(folder.id)).isEqualTo(folder)
  }

  @Test
  fun `an anonymous viewer can load a folder`() {
    val wiki = createWiki()
    val folder = createFolder(wiki, parent = createRootFolder(wiki))

    val loadedFolder = client.wikiFolders
      .findById(testUsers.anonymousViewerContext, folder.id)
      .getOrThrow()

    assertThat(loadedFolder).isEqualTo(folder)
  }

  @Test
  fun `an anonymous viewer cannot create, rename or delete a folder`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val folder = createFolder(wiki, parent = root)

    val createResult = client.wikiFolders
      .create(name = "folder", displayOrder = "b", wikiId = wiki.id) {
        parentFolderId = root.id
      }
      .save(testUsers.anonymousViewerContext)
    val renameResult = client.wikiFolders
      .update(folder.id) {
        name = "renamed"
      }
      .save(testUsers.anonymousViewerContext)
    val deleteResult = client.wikiFolders.deleteById(testUsers.anonymousViewerContext, folder.id)

    assertWriteDenied(createResult)
    assertWriteDenied(renameResult)
    assertWriteDenied(deleteResult)
    assertThat(findFolder(folder.id)).isEqualTo(folder)
  }

  @Test
  fun `rejects a folder whose parent is in another wiki`() {
    val otherWikisRoot = createRootFolder(createWiki())
    val wiki = createWiki()

    val result = client.wikiFolders.create(name = "folder", displayOrder = "a", wikiId = wiki.id) {
      parentFolderId = otherWikisRoot.id
    }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
  }

  @Test
  fun `rejects a folder whose parent does not exist`() {
    val wiki = createWiki()

    val result = client.wikiFolders.create(name = "folder", displayOrder = "a", wikiId = wiki.id) {
      parentFolderId = Int.MAX_VALUE
    }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
  }

  @Test
  fun `rejects an update that puts a folder under another wiki's folder`() {
    val otherWikisRoot = createRootFolder(createWiki())
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val child = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(child.id) { parentFolderId = otherWikisRoot.id }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
    assertThat(findFolder(child.id).parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `rejects an update that puts a folder inside itself`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val folder = createFolder(wiki, parent = root)

    val result = client.wikiFolders.update(folder.id) { parentFolderId = folder.id }.save(viewer)

    assertRejectedForField(result, "parentFolderId")
    assertThat(findFolder(folder.id).parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `rejects an update that puts a folder inside one of its own folders`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val folder = createFolder(wiki, parent = root)
    val folderInside = createFolder(wiki, parent = folder)

    val result = client.wikiFolders.update(folder.id) { parentFolderId = folderInside.id }.save(viewer)

    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    val exception = (result as MutationResult.Failed).exception
    assertThat(exception).isInstanceOf(EntValidationException::class.java)
    assertThat((exception as EntValidationException).violations.map { it.message })
      .contains("A folder cannot be moved into itself or into a folder inside it")
    assertThat(findFolder(folder.id).parentFolderId).isEqualTo(root.id)
  }

  @Test
  fun `allows an update that leaves folders three deep and rejects one that goes deeper`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val secondLevel = createFolder(wiki, parent = root)
    val thirdLevel = createFolder(wiki, parent = secondLevel)
    val folder = createFolder(wiki, parent = root)

    val tooDeep = client.wikiFolders.update(folder.id) { parentFolderId = thirdLevel.id }.save(viewer)
    val threeDeep = client.wikiFolders.update(folder.id) { parentFolderId = secondLevel.id }.save(viewer)

    assertRejectedForField(tooDeep, "parentFolderId")
    assertThat(threeDeep).isInstanceOf(MutationResult.Success::class.java)
    assertThat(findFolder(folder.id).parentFolderId).isEqualTo(secondLevel.id)
  }

  @Test
  fun `a rename is not judged by the move rules, even in a tree that is already too deep`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val secondLevel = createFolder(wiki, parent = root)
    val thirdLevel = createFolder(wiki, parent = secondLevel)
    val fourthLevel = createFolder(wiki, parent = thirdLevel)

    val result = client.wikiFolders.update(fourthLevel.id) { name = "renamed" }.save(viewer)

    assertThat(result).isInstanceOf(MutationResult.Success::class.java)
    assertThat(findFolder(fourthLevel.id).name).isEqualTo("renamed")
  }

  @Test
  fun `refuses to delete a wiki's root folder`() {
    val root = createRootFolder(createWiki())

    val result = client.wikiFolders.deleteById(viewer, root.id)

    assertInvalid(result)
    assertThat(findFolder(root.id)).isEqualTo(root)
  }

  @Test
  fun `refuses to delete a folder that still has a folder or a page in it`() {
    val wiki = createWiki()
    val root = createRootFolder(wiki)
    val folderWithFolder = createFolder(wiki, parent = root)
    createFolder(wiki, parent = folderWithFolder)
    val folderWithPage = createFolder(wiki, parent = root)
    testWikis.createPage(folderWithPage)

    val folderResult = client.wikiFolders.deleteById(viewer, folderWithFolder.id)
    val pageResult = client.wikiFolders.deleteById(viewer, folderWithPage.id)

    assertInvalid(folderResult)
    assertInvalid(pageResult)
    assertThat(findFolder(folderWithFolder.id)).isEqualTo(folderWithFolder)
    assertThat(findFolder(folderWithPage.id)).isEqualTo(folderWithPage)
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

  private fun assertInvalid(result: MutationResult<*>) {
    assertThat(result).isInstanceOf(MutationResult.Failed::class.java)
    assertThat((result as MutationResult.Failed).exception).isInstanceOf(EntValidationException::class.java)
  }
}
