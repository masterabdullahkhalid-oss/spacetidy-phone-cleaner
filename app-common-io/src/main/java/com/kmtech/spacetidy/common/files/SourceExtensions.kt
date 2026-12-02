package com.kmtech.spacetidy.common.files

import com.kmtech.spacetidy.common.ipc.RemoteInputStream
import com.kmtech.spacetidy.common.ipc.remoteInputStream
import okio.Source
import okio.buffer
import java.io.InputStream

fun Source.inputStream(): InputStream {
    return buffer().inputStream()
}

fun Source.remoteInputStream(): RemoteInputStream {
    return inputStream().remoteInputStream()
}