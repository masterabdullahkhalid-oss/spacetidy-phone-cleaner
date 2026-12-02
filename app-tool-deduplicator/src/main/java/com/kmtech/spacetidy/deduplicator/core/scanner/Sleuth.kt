package com.kmtech.spacetidy.deduplicator.core.scanner

import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import kotlinx.coroutines.flow.Flow

interface Sleuth : Progress.Host, Progress.Client {

    suspend fun investigate(searchFlow: Flow<APathLookup<*>>): Set<Duplicate.Group>

    interface Factory {
        suspend fun create(): Sleuth
    }
}