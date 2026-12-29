package com.caseymcguiredotcom.ent.schema

import entkt.schema.EntId
import entkt.schema.EntSchema
import entkt.schema.OnDelete

class Asset : EntSchema(
  tableName = "asset",
  clientName = "assets",
  comment = "A file a user uploaded to the Library.",
) {
  override val id = EntId.long()

  val displayName by string("display_name")
    .immutable()
    .comment("The name shown for the asset: the name of the uploaded file.")

  val storageBucket by string("storage_bucket")
    .immutable()
    .comment("The storage bucket that holds the file. Kept per asset so assets survive a change of bucket.")

  val storageKey by string("storage_key")
    .immutable()
    .comment("The file's key within the storage bucket.")

  val fileType by enum<AssetFileType>("file_type")
    .nullable()
    .comment("The kind of file this is, or null until the upload is confirmed.")

  val sizeInBytes by long("size_in_bytes")
    .nullable()
    .comment("The file's size in bytes as storage reports it, or null until the upload is confirmed.")

  val status by enum<AssetStatus>("status")
    .comment("PENDING while the browser uploads the file, then UPLOADED once it is confirmed in storage, or FAILED.")

  val failureReason by enum<AssetFailureReason>("failure_reason")
    .nullable()
    .comment("Why the upload failed, or null unless the status is FAILED.")

  val user by belongsTo<User>("user_id")
    .onDelete(OnDelete.CASCADE)
    .immutable()

  val createdAt by instant("created_at")
    .defaultNow()
    .immutable()

  val byStorageBucketAndKey = index("asset_storage_bucket_key_idx", storageBucket, storageKey)
    .unique()

  val byUserAndCreatedAt = index("asset_user_id_created_at_idx", user.fk, createdAt)
}
