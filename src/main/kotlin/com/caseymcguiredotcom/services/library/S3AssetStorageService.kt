package com.caseymcguiredotcom.services.library

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.time.Duration

@Service
class S3AssetStorageService(
  private val s3Client: S3Client,
  private val s3Presigner: S3Presigner,
  @Value("\${library.s3.bucket}") private val bucket: String,
) : AssetStorage {
  companion object {
    private val UPLOAD_URL_LIFETIME: Duration = Duration.ofMinutes(15)
  }

  override fun buildUploadUrl(objectKey: String): String {
    val putObjectRequest = PutObjectRequest.builder()
      .bucket(getBucket())
      .key(objectKey)
      .build()

    val presignRequest = PutObjectPresignRequest.builder()
      .signatureDuration(UPLOAD_URL_LIFETIME)
      .putObjectRequest(putObjectRequest)
      .build()

    return s3Presigner.presignPutObject(presignRequest).url().toString()
  }

  override fun findStoredObject(objectKey: String): StoredObject? {
    val request = HeadObjectRequest.builder()
      .bucket(getBucket())
      .key(objectKey)
      .build()

    val head = try {
      s3Client.headObject(request)
    } catch (e: NoSuchKeyException) {
      return null
    }

    return StoredObject(sizeInBytes = head.contentLength(), contentType = head.contentType())
  }

  override fun deleteObject(objectKey: String) {
    val request = DeleteObjectRequest.builder()
      .bucket(getBucket())
      .key(objectKey)
      .build()

    s3Client.deleteObject(request)
  }

  private fun getBucket(): String {
    if (bucket.isBlank()) {
      throw AssetStorageNotConfiguredException()
    }
    return bucket
  }
}
