package com.caseymcguiredotcom.services.library

class ObjectStorageNotConfiguredException : RuntimeException(
  "Asset storage is not set up: library.s3.bucket is blank (set S3_BUCKET)"
)
