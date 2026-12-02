package com.kmtech.spacetidy.deduplicator.core.scanner.burst

import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import java.time.Instant

data class BurstDuplicate(
    override val lookup: APathLookup<*>,
    val capturedAt: Instant,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.BURST

    data class Group(
        override val identifier: Duplicate.Group.Id,
        override val duplicates: Set<BurstDuplicate>,
        override val keeperIdentifier: Duplicate.Id? = null,
    ) : Duplicate.Group {
        override val type: Duplicate.Type
            get() = Duplicate.Type.BURST
    }
}
