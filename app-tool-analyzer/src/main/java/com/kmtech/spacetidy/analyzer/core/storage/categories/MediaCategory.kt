package com.kmtech.spacetidy.analyzer.core.storage.categories

import com.kmtech.spacetidy.analyzer.core.content.ContentGroup
import com.kmtech.spacetidy.common.storage.StorageId

data class MediaCategory(
    override val storageId: StorageId,
    override val groups: Collection<ContentGroup>,
    val spaceUsedOverride: Long? = null,
    val isReadOnly: Boolean = false,
) : ContentCategory {

    override val spaceUsed: Long
        get() = spaceUsedOverride ?: groups.sumOf { it.groupSize }

    enum class MediaType {
        PHOTOS, VIDEOS, AUDIO, DOCUMENTS, OTHER;

        companion object {
            fun classify(fileName: String): MediaType {
                val ext = fileName.substringAfterLast('.', "").lowercase()
                return when (ext) {
                    in PHOTO_EXTS -> PHOTOS
                    in VIDEO_EXTS -> VIDEOS
                    in AUDIO_EXTS -> AUDIO
                    in DOCUMENT_EXTS -> DOCUMENTS
                    else -> OTHER
                }
            }

            private val PHOTO_EXTS = setOf(
                "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif",
                "raw", "dng", "cr2", "nef", "arw", "tiff", "tif",
            )
            private val VIDEO_EXTS = setOf(
                "mp4", "mkv", "avi", "mov", "wmv", "flv", "webm",
                "m4v", "3gp", "ts", "m2ts", "vob", "divx",
            )
            private val AUDIO_EXTS = setOf(
                "mp3", "wav", "flac", "aac", "ogg", "m4a", "wma",
                "opus", "ape", "aiff", "mid", "midi", "amr",
            )
            private val DOCUMENT_EXTS = setOf(
                "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
                "txt", "csv", "epub", "zip", "rar", "7z", "tar", "gz",
                "odt", "ods", "odp", "rtf", "pages", "numbers",
            )
        }
    }
}
