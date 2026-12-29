package com.caseymcguiredotcom.services.library

interface ObjectStorageService {
  fun getBucketForNewUploads(): String

  fun buildUploadUrl(storageBucket: String, storageKey: String): String

  fun findStoredObject(storageBucket: String, storageKey: String): StoredObject?

  fun deleteObject(storageBucket: String, storageKey: String)
}
