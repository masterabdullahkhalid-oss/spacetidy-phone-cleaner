package com.kmtech.spacetidy.deduplicator.core.scanner.media

import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.deduplicator.core.scanner.media.audiohash.AudioFingerprinter
import com.kmtech.spacetidy.deduplicator.core.scanner.phash.phash.PHasher

data class MediaDuplicate(
    override val lookup: APathLookup<*>,
    val audioHash: AudioFingerprinter.Result?,
    val frameHashes: List<PHasher.Result>,
    val similarity: Double,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.MEDIA

    data class Group(
        override val identifier: Duplicate.Group.Id,
        override val duplicates: Set<MediaDuplicate>,
        override val keeperIdentifier: Duplicate.Id? = null,
    ) : Duplicate.Group {
        override val type: Duplicate.Type
            get() = Duplicate.Type.MEDIA
    }
}
