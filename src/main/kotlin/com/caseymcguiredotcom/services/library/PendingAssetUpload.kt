package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset

data class PendingAssetUpload(
  val asset: Asset,
  val uploadUrl: String,
)
