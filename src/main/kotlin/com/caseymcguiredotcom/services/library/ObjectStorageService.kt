package com.caseymcguiredotcom.services.library

import java.nio.file.Path

interface ObjectStorageService {
  fun getBucketForNewUploads(): String

  fun buildUploadUrl(storageBucket: String, storageKey: String): String

  fun findStoredObject(storageBucket: String, storageKey: String): StoredObject?

  fun buildDownloadUrl(storageBucket: String, storageKey: String): String

  fun downloadObject(storageBucket: String, storageKey: String, destination: Path)

  fun deleteObject(storageBucket: String, storageKey: String)
}
