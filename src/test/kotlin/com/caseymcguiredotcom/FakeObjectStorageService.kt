package com.caseymcguiredotcom

import com.caseymcguiredotcom.services.library.ObjectStorageService
import com.caseymcguiredotcom.services.library.ObjectStorageNotConfiguredException
import com.caseymcguiredotcom.services.library.StoredObject
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
@Primary
class FakeObjectStorageService : ObjectStorageService {
  companion object {
    const val BUCKET = "test-bucket"
  }

  var isConfigured = true

  private val storedObjects = ConcurrentHashMap<String, StoredObject>()

  fun store(storageKey: String, storedObject: StoredObject) {
    storedObjects[storageKey] = storedObject
  }

  fun holds(storageKey: String): Boolean {
    return storedObjects.containsKey(storageKey)
  }

  override fun getBucketForNewUploads(): String {
    if (!isConfigured) {
      throw ObjectStorageNotConfiguredException()
    }
    return BUCKET
  }

  override fun buildUploadUrl(storageBucket: String, storageKey: String): String {
    return "https://storage.test/$storageBucket/$storageKey"
  }

  override fun findStoredObject(storageBucket: String, storageKey: String): StoredObject? {
    return storedObjects[storageKey]
  }

  override fun deleteObject(storageBucket: String, storageKey: String) {
    storedObjects.remove(storageKey)
  }
}
