package com.muzhou.droidagent.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.muzhou.droidagent.R
import com.muzhou.droidagent.agent.workspace.Workspace
import com.muzhou.droidagent.agent.workspace.WorkspaceKind

/** 默认工作区与共享工作区按当前语言显示，其余使用用户命名。 */
@Composable
fun workspaceDisplayName(workspace: Workspace): String = when {
    workspace.id == "default" -> stringResource(R.string.chat_default_workspace)
    workspace.kind == WorkspaceKind.EXTERNAL -> stringResource(R.string.shared_workspace)
    else -> workspace.name
}

fun workspaceDisplayName(context: Context, workspace: Workspace): String = when {
    workspace.id == "default" -> context.getString(R.string.chat_default_workspace)
    workspace.kind == WorkspaceKind.EXTERNAL -> context.getString(R.string.shared_workspace)
    else -> workspace.name
}
