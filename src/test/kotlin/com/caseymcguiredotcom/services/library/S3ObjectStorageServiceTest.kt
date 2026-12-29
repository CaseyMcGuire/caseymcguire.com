package com.caseymcguiredotcom.services.library

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner

class S3ObjectStorageServiceTest {
  private val credentials = StaticCredentialsProvider.create(
    AwsBasicCredentials.create("test-access-key", "test-secret-key")
  )

  private val s3Client = S3Client.builder()
    .region(Region.US_EAST_1)
    .credentialsProvider(credentials)
    .build()

  private val s3Presigner = S3Presigner.builder()
    .region(Region.US_EAST_1)
    .credentialsProvider(credentials)
    .build()

  @Test
  fun `new uploads go to the configured bucket`() {
    val storage = S3ObjectStorageService(s3Client, s3Presigner, bucketForNewUploads = "test-bucket")

    assertThat(storage.getBucketForNewUploads()).isEqualTo("test-bucket")
  }

  @Test
  fun `asking for the bucket for new uploads fails when none is set`() {
    val storage = S3ObjectStorageService(s3Client, s3Presigner, bucketForNewUploads = "")

    assertThatThrownBy { storage.getBucketForNewUploads() }
      .isInstanceOf(ObjectStorageNotConfiguredException::class.java)
  }

  @Test
  fun `builds an upload URL for the key in the given bucket`() {
    val storage = S3ObjectStorageService(s3Client, s3Presigner, bucketForNewUploads = "test-bucket")

    val uploadUrl = storage.buildUploadUrl("other-bucket", "assets/1/report.pdf")

    assertThat(uploadUrl).startsWith("https://other-bucket.s3.amazonaws.com/assets/1/report.pdf?")
    assertThat(uploadUrl).contains("X-Amz-Signature=")
    assertThat(uploadUrl).contains("X-Amz-Expires=900")
  }
}
