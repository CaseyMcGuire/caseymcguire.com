package com.caseymcguiredotcom.services.library

import com.caseymcguiredotcom.ent.Asset
import com.caseymcguiredotcom.ent.AssetChunk

data class AssetSearchResult(
  val asset: Asset,
  val chunk: AssetChunk,
  val similarity: Double,
)
