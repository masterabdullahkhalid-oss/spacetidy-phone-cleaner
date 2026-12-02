package com.kmtech.spacetidy.common.shell.ipc;

import com.kmtech.spacetidy.common.ipc.RemoteInputStream;
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsCmd;
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsResult;

interface ShellOpsConnection {

   ShellOpsResult execute(in ShellOpsCmd cmd);

   RemoteInputStream executeStream(in ShellOpsCmd cmd);

}