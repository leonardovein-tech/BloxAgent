package com.muzhou.droidagent.agent.mcp

import com.muzhou.droidagent.agent.AgentStrings
import com.muzhou.droidagent.agent.tool.AgentTool
import com.muzhou.droidagent.agent.tool.ToolContext
import com.muzhou.droidagent.agent.tool.ToolResult
import com.muzhou.droidagent.agent.tool.Schemas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject

class McpManager(
    private val httpFactory: () -> okhttp3.OkHttpClient = { HttpMcpClient.defaultHttp() },
) {
    private val clients = LinkedHashMap<String, HttpMcpClient>()
    private val mutex = Mutex()
    private val _states = MutableStateFlow<List<McpServerState>>(emptyList())
    val states: StateFlow<List<McpServerState>> = _states.asStateFlow()

    suspend fun reload(configs: List<McpServerConfig>) = mutex.withLock {
        val enabled = configs.filter { it.enabled }
        val removed = clients.keys.filter { id -> enabled.none { it.id == id } }
        removed.forEach { id -> clients.remove(id)?.close() }
        _states.value = enabled.map { McpServerState(it) }
        for (config in enabled) {
            val old = clients[config.id]
            if (old != null && !old.matches(config)) {
                runCatching { old.close() }
                clients.remove(config.id)
            }
            val client = clients.getOrPut(config.id) { HttpMcpClient(config, httpFactory()) }
            try {
                client.connect()
                val tools = client.listTools()
                updateState(config.id) { it.copy(connected = true, tools = tools, error = null) }
            } catch (e: Exception) {
                updateState(config.id) {
                    it.copy(connected = false, tools = emptyList(), error = e.message ?: "connection failed")
                }
            }
        }
    }

    suspend fun closeAll() = mutex.withLock {
        clients.values.forEach { runCatching { it.close() } }
        clients.clear()
        _states.value = emptyList()
    }

    fun tools(): List<AgentTool> {
        val used = HashSet<String>()
        val result = ArrayList<AgentTool>()
        _states.value.filter { it.connected }.forEach { state ->
            state.tools.forEach { remote ->
                val base = McpToolProxy.buildToolName(remote.name)
                var name = base
                var suffix = 2
                while (!used.add(name)) {
                    val tail = "_$suffix"
                    name = base.take(64 - tail.length) + tail
                    suffix++
                }
                result.add(McpToolProxy(this, state.config, remote, name))
            }
        }
        return result
    }

    fun summary(): List<String> = _states.value.map { state ->
        val suffix = when {
            state.connected -> "connected, ${state.tools.size} tools"
            state.error != null -> "connection failed: ${state.error}"
            else -> "not connected"
        }
        "- ${state.config.name}: $suffix"
    }

    suspend fun callTool(
        serverId: String,
        toolName: String,
        arguments: JsonObject,
        strings: AgentStrings = AgentStrings.Chinese,
    ): ToolResult {
        val state = _states.value.firstOrNull { it.config.id == serverId }
            ?: return ToolResult(strings.mcpNotReady(), isError = true)
        val client = mutex.withLock {
            clients[serverId] ?: return@withLock null
        } ?: return ToolResult("MCP server not connected: ${state.config.name}", isError = true)
        return try {
            val result = client.callTool(toolName, arguments)
            val text = buildString {
                result.content.forEach { part ->
                    when (part.type) {
                        "text" -> append(part.text.orEmpty())
                        "image" -> append("[image ${part.mimeType ?: "image"}, base64 ${part.data?.length ?: 0} chars]")
                        "resource" -> {
                            val resource = part.resource
                            if (resource?.text != null) append(resource.text)
                            else append("[resource ${resource?.uri ?: part.uri ?: ""}]")
                        }
                        "resource_link" -> append("[resource link ${part.uri.orEmpty()}]")
                        else -> append(part.text ?: part.data ?: "")
                    }
                    append('\n')
                }
                result.structuredContent?.takeIf { it.isNotEmpty() }?.let { append(it.toString()) }
            }.trim()
            ToolResult(
                content = text.ifEmpty { "(MCP tool succeeded with no text output)" },
                isError = result.isError == true,
                summary = "MCP · ${state.config.name}",
            )
        } catch (e: Exception) {
            ToolResult(
                strings.mcpCallFailed(e.message),
                isError = true,
                summary = strings.mcpCallFailedSummary(),
            )
        }
    }

    private fun updateState(id: String, transform: (McpServerState) -> McpServerState) {
        _states.value = _states.value.map { if (it.config.id == id) transform(it) else it }
    }
}

class McpToolProxy(
    private val manager: McpManager,
    private val server: McpServerConfig,
    private val remote: McpToolInfo,
    override val name: String,
) : AgentTool {
    override val description: String
        get() = "[MCP: ${server.name}] " + (remote.description ?: remote.name)
    override val parameters: JsonObject
        get() = remote.inputSchema ?: Schemas.objectSchema(emptyMap())
    override val mutating: Boolean
        get() = remote.annotations?.readOnlyHint != true

    override fun summarize(arguments: JsonObject): String = "MCP ${server.name} · ${remote.name}"

    override suspend fun execute(arguments: JsonObject, ctx: ToolContext): ToolResult =
        manager.callTool(server.id, remote.name, arguments, ctx.settings.strings)

    companion object {
        /**
         * 调用名只取决于 MCP 工具自身名称，与服务器配置名无关。
         * 只保留 ASCII 字母、数字、`_`、`-`，前缀 `mcp_` 避免与内置工具冲突。
         */
        fun buildToolName(toolName: String): String {
            val base = "mcp_" + sanitize(toolName)
            if (base.length <= 64) return base
            val hash = Integer.toHexString(toolName.hashCode())
            return base.take(55) + "_" + hash
        }

        private fun sanitize(value: String): String =
            value.map { ch ->
                when {
                    ch in 'a'..'z' || ch in 'A'..'Z' -> ch.lowercaseChar()
                    ch in '0'..'9' || ch == '_' || ch == '-' -> ch
                    else -> '_'
                }
            }.joinToString("")
                .replace(Regex("_+"), "_")
                .trim('_')
                .ifEmpty { "tool" }
    }
}
