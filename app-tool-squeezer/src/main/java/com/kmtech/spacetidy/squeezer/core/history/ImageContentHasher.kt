package com.kmtech.spacetidy.squeezer.core.history

import dagger.Reusable
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.hashing.Hasher
import com.kmtech.spacetidy.common.hashing.hash
import com.kmtech.spacetidy.squeezer.core.ContentId
import com.kmtech.spacetidy.squeezer.core.ContentIdentifier
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Reusable
class ImageContentHasher @Inject constructor(
    private val gatewaySwitch: GatewaySwitch,
    private val dispatcherProvider: DispatcherProvider,
) {

    suspend fun computeHash(path: APath): ContentIdentifier.ImageHash = withContext(dispatcherProvider.IO) {
        val hash = gatewaySwitch.file(path, readWrite = false).source().hash(Hasher.Type.SHA256).format()
        ContentIdentifier.ImageHash(ContentId(hash))
    }
}
