package com.caseymcguiredotcom.services.library

interface AssetStorage {
  fun buildUploadUrl(objectKey: String): String

  fun findStoredObject(objectKey: String): StoredObject?

  fun deleteObject(objectKey: String)
}
