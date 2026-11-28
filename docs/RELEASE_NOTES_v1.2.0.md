# DroidAgent 1.2.0 发布说明 / Release Notes

- 版本 / Version：`1.2.0`（versionCode 4）
- 系统要求 / Requirement：Android 8.0（API 26）及以上
- 发布页 / Releases：<https://github.com/muzhou07/DroidAgent/releases>

---

## 中文

### 新增

- **完整英文界面**：全部界面文案、Agent 系统提示词、工具描述、参数说明与错误信息支持中英双语。
- **语言设置**：设置 → 应用 → 语言，可选跟随系统 / 简体中文 / English，切换后立即生效；默认工作区、新对话、共享工作区名称同步切换。
- **Plan / Action 模式**：Plan 只提供只读工具与规划能力，运行期不注册写入与命令工具；入口位于输入区思考强度左侧，也可在设置 → Agent 设置切换。
- **工具管理**：支持按显示名、调用名或简介搜索；内置工具与已连接 MCP 工具统一管理，可逐个开关，关闭后下次发送消息生效。
- **沉浸式系统栏**：内容延伸到状态栏与导航栏后方，支持全面屏手势与三键导航。

### 改进

- 思考与工具执行卡片统一为单行布局，工具名旁直接显示命令、路径、URL 等关键内容，右侧显示等待 / 运行 / 完成 / 失败状态。
- 上下文压缩后仅在会话中显示一行「上下文已压缩」，不再展示摘要正文，连续压缩不重复追加。
- 工具管理与侧栏搜索框统一胶囊样式，占位文字与光标垂直对齐。
- Shell 后端统一命名为 `Built-in Shell`，界面显示「本地终端 / Local terminal」。
- 设置弹窗改版，底部 Sheet 与固定底栏统一避让安全区。

### 修复

- 修复思考中途停止后，下一轮请求回传空 assistant 消息导致 HTTP 400（Invalid assistant message）：请求前过滤纯思考/空消息、丢弃孤立工具结果、补齐被中断的工具结果，并不再回传 `reasoning_content`。
- 工具卡片失败状态改用持久化的 `is_error` 标记判断，不再依赖中文错误前缀，英文界面下失败的调用也能正确显示为失败。
- 修复启动时空草稿清理失效的问题（此前只匹配中文默认标题，重命名后永远删不掉）。
- 修复 MCP 工具调用名受服务器配置名影响、且可能包含非 ASCII 字符导致接口报错的问题。

### 兼容性

- MCP 工具调用名改为 `mcp_<tool>`（仅 ASCII，重名自动追加序号）。旧版本保存的「已禁用 MCP 工具」记录使用 `mcp__server__tool` 格式，升级后不再匹配，相关工具会重新启用。
- Android 15 及以上直接使用官方 `enableEdgeToEdge()`；Android 15 以下手动延伸布局、导航栏透明并关闭对比度强制，刘海区域使用 shortEdges。
- 最低支持版本仍为 Android 8.0（API 26），数据库结构未变更。

### 产物与校验

| 产物 | 大小 | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,120,399 | `093F51F229C0A062DCFA1918C4D060652AC78A9DEBA05FA285574AB921C7343B` |
| `app-release.apk`（已签名） | 2,193,091 | `9EC29CB20ABF69EE712913C8C735F4F76D34BDF1B6EDF4415ADEBAD0A23104FD` |

- 签名：APK Signature Scheme v2，别名 `droidagent`，RSA 4096
- 证书 SHA-256：`97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### 验证

- 单元测试（agent + app）通过，`lintDebug` 0 errors。
- 签名 Release 在 Xiaomi 17 Pro（HyperOS 4 / Android 17）实机验证：对话、工具调用、审批、文件、终端、MCP、语言切换、手势与三键导航下的沉浸式系统栏。

---

## English

### Added

- **Full English UI**: every screen, the agent system prompt, tool descriptions, parameter docs, and error messages are bilingual.
- **Language setting**: Settings → App → Language with follow-system / Simplified Chinese / English, applied immediately. Default workspace, new chat, and shared workspace names follow the language.
- **Plan / Action modes**: Plan exposes only read-only tools and planning, and does not register write or shell tools at runtime. The switch sits left of the reasoning control and in Settings → Agent settings.
- **Tool management**: search by display name, callable name, or description; built-in and connected MCP tools are managed in one place, toggled individually, and applied from the next message.
- **Immersive system bars**: content extends behind the status and navigation bars for both gesture and three-button navigation.

### Improved

- Reasoning and tool cards share a single-line layout: the tool name is followed by the command, path, or URL, with a waiting / running / done / failed indicator on the right.
- Context compaction now shows a single "Context compacted" line instead of the summary body, and consecutive compactions do not duplicate it.
- Tool management and drawer search fields share the same pill style, with placeholder and cursor vertically aligned.
- The shell backend is consistently named `Built-in Shell` and shown as "Local terminal" in the UI.
- Reworked settings dialogs; bottom sheets and fixed bottom bars respect the safe area consistently.

### Fixed

- Fixed HTTP 400 (Invalid assistant message) after stopping mid-reasoning: history is filtered before each request (empty assistant messages dropped, orphan tool results dropped, interrupted tool results filled in) and `reasoning_content` is no longer echoed back.
- Tool card failure state now uses a persisted `is_error` flag instead of a Chinese error prefix, so failures display correctly in English.
- Fixed empty draft cleanup at startup (it only matched the Chinese default title and never matched after the title was localized).
- Fixed MCP call names being affected by the server's configured name and containing non-ASCII characters that broke the API.

### Compatibility

- MCP tools are called as `mcp_<tool>` (ASCII only; duplicates get a numeric suffix). Disabled-tool records saved by older versions use the `mcp__server__tool` format and no longer match, so those tools are re-enabled after upgrading.
- Android 15 and above use the official `enableEdgeToEdge()`; below Android 15 the app extends the layout manually, makes system bars transparent, disables contrast enforcement, and uses shortEdges for cutouts.
- Minimum supported version is still Android 8.0 (API 26); the database schema is unchanged.

### Artifacts

| Artifact | Size | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,120,399 | `093F51F229C0A062DCFA1918C4D060652AC78A9DEBA05FA285574AB921C7343B` |
| `app-release.apk` (signed) | 2,193,091 | `9EC29CB20ABF69EE712913C8C735F4F76D34BDF1B6EDF4415ADEBAD0A23104FD` |

- Signing: APK Signature Scheme v2, alias `droidagent`, RSA 4096
- Certificate SHA-256: `97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### Verification

- Unit tests (agent + app) pass; `lintDebug` reports 0 errors.
- The signed release was verified on a Xiaomi 17 Pro (HyperOS 4 / Android 17): chat, tool calls, approvals, files, terminal, MCP, language switching, and immersive bars under both gesture and three-button navigation.
