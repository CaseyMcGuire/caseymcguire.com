package com.caseymcguiredotcom.services.library

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Duration

@Service
class S3ObjectStorageService(
  private val s3Client: S3Client,
  private val s3Presigner: S3Presigner,
  @Value("\${library.s3.bucket}") private val bucketForNewUploads: String,
) : ObjectStorageService {
  companion object {
    private val UPLOAD_URL_LIFETIME: Duration = Duration.ofMinutes(15)
    private val DOWNLOAD_URL_LIFETIME: Duration = Duration.ofMinutes(15)
  }

  override fun getBucketForNewUploads(): String {
    if (bucketForNewUploads.isBlank()) {
      throw ObjectStorageNotConfiguredException()
    }
    return bucketForNewUploads
  }

  override fun buildUploadUrl(storageBucket: String, storageKey: String): String {
    val putObjectRequest = PutObjectRequest.builder()
      .bucket(storageBucket)
      .key(storageKey)
      .build()

    val presignRequest = PutObjectPresignRequest.builder()
      .signatureDuration(UPLOAD_URL_LIFETIME)
      .putObjectRequest(putObjectRequest)
      .build()

    return s3Presigner.presignPutObject(presignRequest).url().toString()
  }

  override fun findStoredObject(storageBucket: String, storageKey: String): StoredObject? {
    val request = HeadObjectRequest.builder()
      .bucket(storageBucket)
      .key(storageKey)
      .build()

    val head = try {
      s3Client.headObject(request)
    } catch (e: NoSuchKeyException) {
      return null
    }

    return StoredObject(sizeInBytes = head.contentLength(), contentType = head.contentType())
  }

  override fun buildDownloadUrl(storageBucket: String, storageKey: String): String {
    val getObjectRequest = GetObjectRequest.builder()
      .bucket(storageBucket)
      .key(storageKey)
      .build()

    val presignRequest = GetObjectPresignRequest.builder()
      .signatureDuration(DOWNLOAD_URL_LIFETIME)
      .getObjectRequest(getObjectRequest)
      .build()

    return s3Presigner.presignGetObject(presignRequest).url().toString()
  }

  override fun downloadObject(storageBucket: String, storageKey: String, destination: Path) {
    val request = GetObjectRequest.builder()
      .bucket(storageBucket)
      .key(storageKey)
      .build()

    s3Client.getObject(request).use { content ->
      Files.copy(content, destination, StandardCopyOption.REPLACE_EXISTING)
    }
  }

  override fun deleteObject(storageBucket: String, storageKey: String) {
    val request = DeleteObjectRequest.builder()
      .bucket(storageBucket)
      .key(storageKey)
      .build()

    s3Client.deleteObject(request)
  }
}
