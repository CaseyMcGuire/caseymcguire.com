package com.caseymcguiredotcom.services.library

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner

class S3AssetStorageServiceTest {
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
  fun `builds an upload URL for the object in the bucket`() {
    val storage = S3AssetStorageService(s3Client, s3Presigner, bucket = "test-bucket")

    val uploadUrl = storage.buildUploadUrl("assets/1/report.pdf")

    assertThat(uploadUrl).startsWith("https://test-bucket.s3.amazonaws.com/assets/1/report.pdf?")
    assertThat(uploadUrl).contains("X-Amz-Signature=")
    assertThat(uploadUrl).contains("X-Amz-Expires=900")
  }

  @Test
  fun `building an upload URL fails when no bucket is set`() {
    val storage = S3AssetStorageService(s3Client, s3Presigner, bucket = "")

    assertThatThrownBy { storage.buildUploadUrl("assets/1/report.pdf") }
      .isInstanceOf(AssetStorageNotConfiguredException::class.java)
  }

  @Test
  fun `finding a stored object fails when no bucket is set`() {
    val storage = S3AssetStorageService(s3Client, s3Presigner, bucket = "")

    assertThatThrownBy { storage.findStoredObject("assets/1/report.pdf") }
      .isInstanceOf(AssetStorageNotConfiguredException::class.java)
  }

  @Test
  fun `deleting an object fails when no bucket is set`() {
    val storage = S3AssetStorageService(s3Client, s3Presigner, bucket = "")

    assertThatThrownBy { storage.deleteObject("assets/1/report.pdf") }
      .isInstanceOf(AssetStorageNotConfiguredException::class.java)
  }
}
