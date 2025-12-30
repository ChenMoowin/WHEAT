package com.chr.a202318120224.wheat.model

data class AMapResponse(
    val status: String,
    val pois: List<AMapPoi>?
)

data class AMapPoi(
    val name: String,
    val type: String?,
    val distance: String?,

    // ⚠️ 核心修改：改成 Any?，这样无论是 {} 还是 [] 都能接住，不会崩
    val biz_ext: Any?,

    val photos: List<Photo>?
)

data class Photo(
    val url: String?
)
