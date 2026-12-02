package com.kmtech.spacetidy.squeezer.core

import com.kmtech.spacetidy.common.files.APathLookup

data class CompressibleVideo(
    override val lookup: APathLookup<*>,
    override val mimeType: String,
    override val estimatedCompressedSize: Long? = null,
    override val priorCompression: PriorCompression? = null,
    val durationMs: Long,
    val bitrateBps: Long,
) : CompressibleMedia {

    companion object {
        const val MIME_TYPE_MP4 = "video/mp4"

        val SUPPORTED_MIME_TYPES = setOf(MIME_TYPE_MP4)
    }
}
