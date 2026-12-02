package com.kmtech.spacetidy.deduplicator.core.scanner.checksum

import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.hashing.Hasher
import com.kmtech.spacetidy.deduplicator.core.Duplicate

data class ChecksumDuplicate(
    override val lookup: APathLookup<*>,
    val hash: Hasher.Result,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.CHECKSUM

    data class Group(
        override val duplicates: Set<ChecksumDuplicate>,
        override val identifier: Duplicate.Group.Id,
        override val keeperIdentifier: Duplicate.Id? = null,
    ) : Duplicate.Group {

        override val type: Duplicate.Type
            get() = Duplicate.Type.CHECKSUM

        val preview: APathLookup<*>
            get() = duplicates.first().lookup
    }
}