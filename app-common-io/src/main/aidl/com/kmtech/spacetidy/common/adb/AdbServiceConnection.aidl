package com.kmtech.spacetidy.common.adb;

import com.kmtech.spacetidy.common.files.local.ipc.FileOpsConnection;
import com.kmtech.spacetidy.common.pkgs.pkgops.ipc.PkgOpsConnection;
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsConnection;

interface AdbServiceConnection {
    String checkBase();

    FileOpsConnection getFileOps();

    PkgOpsConnection getPkgOps();

    ShellOpsConnection getShellOps();
}