package com.kmtech.spacetidy.swiper.core

import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.APathLookup

data class SwipeItem(
    val id: Long,
    val sessionId: String,
    val itemIndex: Int,
    val lookup: APathLookup<APath>,
    val decision: SwipeDecision,
)
