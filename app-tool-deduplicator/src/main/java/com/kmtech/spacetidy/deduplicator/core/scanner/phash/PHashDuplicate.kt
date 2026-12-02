package com.kmtech.spacetidy.deduplicator.core.scanner.phash

import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.deduplicator.core.scanner.phash.phash.PHasher

data class PHashDuplicate(
    override val lookup: APathLookup<*>,
    val hash: PHasher.Result,
    val similarity: Double,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.PHASH

    data class Group(
        override val identifier: Duplicate.Group.Id,
        override val duplicates: Set<PHashDuplicate>,
        override val keeperIdentifier: Duplicate.Id? = null,
    ) : Duplicate.Group {
        override val type: Duplicate.Type
            get() = Duplicate.Type.PHASH
    }
}