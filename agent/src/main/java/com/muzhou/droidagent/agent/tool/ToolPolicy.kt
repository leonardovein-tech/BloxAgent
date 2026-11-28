package com.muzhou.droidagent.agent.tool

import com.muzhou.droidagent.agent.AgentMode
import com.muzhou.droidagent.agent.AgentSettings
import com.muzhou.droidagent.agent.PermissionMode

/**
 * 运行期的工具能力边界。
 *
 * 规划阶段用它裁剪注册表，执行阶段用它做二次兜底，确保 Plan / 只读模式
 * 不是只靠系统提示词约束，而是即使模型强行请求写操作也会被拒绝。
 */
object ToolPolicy {

    /** 返回拒绝原因；`null` 表示当前模式允许调用该工具。 */
    fun blockedReason(tool: AgentTool, settings: AgentSettings): String? {
        if (!tool.mutating) return null
        return when {
            settings.agentMode == AgentMode.PLAN -> settings.strings.planBlocked(tool.name)
            settings.permissionMode == PermissionMode.READ_ONLY -> settings.strings.readOnlyBlocked(tool.name)
            else -> null
        }
    }

    fun allows(tool: AgentTool, settings: AgentSettings): Boolean =
        blockedReason(tool, settings) == null
}
