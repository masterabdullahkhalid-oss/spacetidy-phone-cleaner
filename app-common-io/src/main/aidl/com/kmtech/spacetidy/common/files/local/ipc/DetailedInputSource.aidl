package com.kmtech.spacetidy.common.files.local.ipc;

import com.kmtech.spacetidy.common.ipc.RemoteInputStream;
import com.kmtech.spacetidy.common.files.local.LocalPath;

interface DetailedInputSource {
    LocalPath path();
    long length();
    RemoteInputStream input();
}