package com.kmtech.spacetidy.common.files.local.ipc

import com.kmtech.spacetidy.common.files.local.LocalPath
import com.kmtech.spacetidy.common.files.remoteInputStream
import com.kmtech.spacetidy.common.ipc.RemoteInputStream
import okio.Source

data class DetailedInputSourceWrap(
    val path: LocalPath,
    val input: Source,
    val length: Long = -1
) : DetailedInputSource.Stub() {

    override fun path(): LocalPath = path

    override fun input(): RemoteInputStream = input.remoteInputStream()

    override fun length(): Long = length

}