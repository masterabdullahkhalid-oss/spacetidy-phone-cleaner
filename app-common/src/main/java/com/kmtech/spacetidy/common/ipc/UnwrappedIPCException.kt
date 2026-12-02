package com.kmtech.spacetidy.common.ipc

import java.io.IOException

class UnwrappedIPCException(
    message: String
) : IOException(message)