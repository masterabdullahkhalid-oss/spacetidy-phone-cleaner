package com.kmtech.spacetidy.common.root.service;

import com.kmtech.spacetidy.common.files.local.ipc.FileOpsConnection;
import com.kmtech.spacetidy.common.pkgs.pkgops.ipc.PkgOpsConnection;
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsConnection;

interface RootServiceConnection {
    String checkBase();

    FileOpsConnection getFileOps();

    PkgOpsConnection getPkgOps();

    ShellOpsConnection getShellOps();
}