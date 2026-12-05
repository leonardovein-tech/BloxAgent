# DroidAgent 1.3.0 发布说明 / Release Notes

- 版本 / Version：`1.3.0`（versionCode 5）
- 系统要求 / Requirement：Android 8.0（API 26）及以上
- 发布页 / Releases：<https://github.com/muzhou07/DroidAgent/releases>

---

## 中文

### 新增

- **并发子代理**：设置 → Agent → 子代理可开启“并发执行”，并设置最大并发子代理数（默认关闭、初始为 3，可自行调高，无硬上限）；开启后同一轮的多个 `task` 调用会同时运行，卡片按调用顺序展示运行状态，审批请求串行弹出。
- **聊天输入区模型切换**：输入区的设置图标替换为选择模型按钮，打开与设置页相同的选择弹窗；点击选项只移动对勾，点「完成」才生效。
- **多提供商与多模型**：模型与 API 页面支持多个提供商，每个提供商配置名称、Base URL、API Key 与任意数量模型，并随时切换当前模型；旧的单提供商配置会自动迁移为第一个提供商。提供商名称必填且唯一（默认按域名生成，如 Deepseek），Base URL 缺少协议时自动补 `https://`，HTTPS 失败自动回退 HTTP。模型列表在打开提供商时从 `GET /models` 自动拉取，可刷新，也支持手动添加；模型以胶囊标签展示，超过 10 个时显示搜索框。提供商可单独启用或关闭，状态点为绿色（连接正常）、红色（连接失败）、灰色（已关闭）。

### 改进

- **全屏搜索**：点击侧栏搜索框后，整个侧栏（对话列表）与搜索框一起向右扩展铺满屏幕，搜索框左端右移为返回按钮让位；返回时反向收回。全屏后页面清爽，不保留上一次的搜索内容；结果卡片显示会话标题、命中的对话片段，关键词蓝色高亮；选中结果直接进入会话。展开后的搜索页与工具管理页共用页面背景、带阴影的白色胶囊搜索框与圆形返回按钮。
- **统一返回按钮**：设置、文件、终端、搜索等页面的返回与向上导航统一为同一款带底部阴影的圆形按钮。
- **会话内提示统一**：移除胶囊提示条；上下文压缩不再插入提示；子代理状态合并进任务卡片；后台任务完成等提示改为普通灰色文字，错误仍为红色文字。

### 修复

- 修复多个子代理并行执行时，子代理提示与任务卡片顺序错乱的问题；子代理运行状态合并进任务卡片（运行中转圈、完成打勾、失败红叉），不再单独输出提示行。
- 修复提供商与模型状态：可以关闭最后一个已启用的提供商；关闭当前提供商后模型区显示「无可用模型」，不再沿用上一个提供商的模型名；有模型的已启用提供商会自动优先；模型选择弹窗只列出已启用且有模型的提供商；删除全部提供商后重启不会恢复旧配置；编辑已有提供商时保留启用/关闭状态；无可用模型时发送消息会给出提示并保留输入内容。

### 兼容性

- 升级后旧的单提供商配置会自动迁移，不会丢失名称、地址、密钥与模型列表。
- 数据库结构未变更；最低支持版本仍为 Android 8.0（API 26）。

### 产物与校验

| 产物 | 大小 | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,231,471 | `540186A1BEA11FA56733F0DDFC2B4DFB3EB909397F05E5FC473D0E9FFF888F7A` |
| `app-release.apk`（已签名） | 2,238,631 | `147BBA72F9A86DC0AF1BE8FC80CF50FA5898C8C088FF8CDCE37B3A601241C336` |

- 签名：APK Signature Scheme v2，别名 `droidagent`，RSA 4096
- 证书 SHA-256：`97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### 验证

- `:agent:testDebugUnitTest`、`:app:testDebugUnitTest`（含新增的提供商选择测试）通过，`lintDebug` 0 errors。
- 签名 Release 构建通过 `apksigner verify`。
- 模拟器验证：提供商关闭/启用、关闭最后一个提供商、无模型提示、模型弹窗空状态、删除全部提供商后重启、搜索展开/返回/选中、无可用模型时发送拦截。

---

## English

### Added

- **Parallel subagents**: Settings → Agent → Subagents enables "Run in parallel" and sets the maximum concurrent subagents (off by default, starts at 3, no upper bound). Multiple `task` calls in one round then run at the same time, with cards kept in call order and approval requests queued one at a time.
- **Model switcher in the composer**: the settings icon is replaced by a model button that opens the same picker as settings; tapping an option only moves the checkmark, and "Done" applies it.
- **Multiple providers and models**: the Model and API page supports several providers, each with a name, base URL, API key, and any number of models, and the active model can be switched at any time. Existing single-provider settings migrate to the first provider. Provider names are required and unique (defaults derive from the host, e.g. Deepseek), the base URL is completed with `https://` when missing a scheme, and HTTPS failures fall back to HTTP. Model lists are fetched from `GET /models` when a provider is opened, can be refreshed, and can also be added by hand; models render as chips with a search field above 10 models. Providers can be enabled or disabled individually, with a green (connected), red (failed), or gray (disabled) status dot.

### Improved

- **Full-screen search**: tapping the drawer search field expands the whole drawer (conversation list) and the search field to the right until they fill the screen; the field's left edge slides right to make room for a back button. Closing reverses the motion. The page opens clean without previous search content; result cards show the session title, matched excerpt, and blue highlights; selecting a result opens the chat. The expanded search page shares the tool management page's background, shadowed white search pill, and circular back button.
- **Unified back buttons**: settings, files, terminal, and search pages use the same circular back/up button with a soft shadow.
- **Unified in-chat notices**: removed the pill-style bubbles; context compaction no longer inserts a message; subagent state lives on the task card; background job notices render as plain muted text while errors stay red.

### Fixed

- Fixed scrambled ordering between subagent notices and task cards when several subagents run in parallel; subagent state now lives on the task card (spinner while running, check when done, red cross on failure) instead of separate notice rows.
- Fixed provider/model state handling: the last enabled provider can now be turned off; disabling the active provider shows "No available model" instead of the previous provider's model name; enabled providers with models are preferred automatically; the model picker only lists enabled providers with models; deleting all providers survives a restart without restoring legacy settings; editing a provider preserves its enabled/disabled state; sending a message without an available model shows a notice and keeps the draft.

### Compatibility

- Existing single-provider settings migrate automatically; names, URLs, keys, and model lists are preserved.
- The database schema is unchanged; the minimum supported version is still Android 8.0 (API 26).

### Artifacts

| Artifact | Size | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,231,471 | `540186A1BEA11FA56733F0DDFC2B4DFB3EB909397F05E5FC473D0E9FFF888F7A` |
| `app-release.apk` (signed) | 2,238,631 | `147BBA72F9A86DC0AF1BE8FC80CF50FA5898C8C088FF8CDCE37B3A601241C336` |

- Signing: APK Signature Scheme v2, alias `droidagent`, RSA 4096
- Certificate SHA-256: `97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### Verification

- `:agent:testDebugUnitTest`, `:app:testDebugUnitTest` (including the new provider selection tests), and `lintDebug` (0 errors) pass.
- The signed release build passes `apksigner verify`.
- Emulator checks: provider toggling, turning off the last provider, no-model states, empty model picker, deleting all providers across a restart, search expand/back/select, and the no-model send guard.
