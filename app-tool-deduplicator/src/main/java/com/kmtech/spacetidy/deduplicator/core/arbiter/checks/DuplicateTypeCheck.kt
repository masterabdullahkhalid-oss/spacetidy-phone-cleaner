package com.kmtech.spacetidy.deduplicator.core.arbiter.checks

import dagger.Reusable
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.deduplicator.core.arbiter.ArbiterCheck
import com.kmtech.spacetidy.deduplicator.core.arbiter.ArbiterCriterium
import javax.inject.Inject

@Reusable
class DuplicateTypeCheck @Inject constructor() : ArbiterCheck {

    suspend fun favorite(
        before: List<Duplicate>,
        criterium: ArbiterCriterium.DuplicateType,
    ): List<Duplicate> = when (criterium.mode) {
        ArbiterCriterium.DuplicateType.Mode.PREFER_CHECKSUM -> before.sortedBy { it.type.toPriority() }
        ArbiterCriterium.DuplicateType.Mode.PREFER_PHASH -> before.sortedByDescending { it.type.toPriority() }
    }

    suspend fun favoriteGroups(
        before: List<Duplicate.Group>,
        criterium: ArbiterCriterium.DuplicateType
    ): List<Duplicate.Group> = when (criterium.mode) {
        ArbiterCriterium.DuplicateType.Mode.PREFER_CHECKSUM -> before.sortedBy { it.type.toPriority() }
        ArbiterCriterium.DuplicateType.Mode.PREFER_PHASH -> before.sortedByDescending { it.type.toPriority() }
    }

    // Smaller number is better
    fun Duplicate.Type.toPriority() = when (this) {
        Duplicate.Type.CHECKSUM -> 1
        Duplicate.Type.PHASH -> 2
        Duplicate.Type.MEDIA -> 2
        Duplicate.Type.BURST -> 2
    }
}
