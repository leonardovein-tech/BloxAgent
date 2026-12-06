# DroidAgent 1.3.1 发布说明 / Release Notes

- 版本 / Version：`1.3.1`（versionCode 6）
- 系统要求 / Requirement：Android 8.0（API 26）及以上
- 发布页 / Releases：<https://github.com/muzhou07/DroidAgent/releases>

---

## 中文

### 新增

- **系统文件应用快速入口**：默认工作区通过 `DocumentsProvider` 注册到系统「文件」应用侧栏（类似 Termux），可直接浏览、编辑与复制工作区文件；仅暴露默认工作区，并受系统签名权限保护。

### 改进

- **多个思考块可同时展开**：当前推理自动展开；手动展开的历史思考块会保持，支持同时查看多段推理。
- **文件页格式限制**：仅允许打开文本/代码文件，且不超过 1 MB；二进制、图片、压缩包、Office/PDF 等会提示无法打开，避免读取不支持的文件导致卡死。SAF 工作区即使不返回文件大小，也会按字节上限读取。

### 修复

- 修复提供商列表为空时仍显示多余分隔线的问题；现在只显示「添加提供商」入口。

### 兼容性

- 数据库结构未变更，最低支持版本仍为 Android 8.0（API 26）。
- 系统「文件」应用中的入口由系统签名权限保护，不会暴露其他工作区或应用数据。

### 产物与校验

| 产物 | 大小 | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,249,443 | `1FE5CBDF411521DD7724DCBA8B49C9198E48036D531DA37456B61C678DA9DC7C` |
| `app-release.apk`（已签名） | 2,256,591 | `C6A4C1C81851ED9F6C59383B71B2591FF04D328C57540BC131AA934B736971FF` |

- 签名：APK Signature Scheme v2，别名 `droidagent`，RSA 4096
- 证书 SHA-256：`97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### 验证

- 模拟器验证：连续展开多个思考块、文件格式拦截与文本文件打开、系统「文件」应用侧栏入口与默认工作区浏览。
- `:app:testDebugUnitTest`（含文件格式测试）与 `lintDebug` 通过，Debug / Release 构建成功。

---

## English

### Added

- **System Files shortcut**: the default workspace is registered with the system Files app through a `DocumentsProvider` (like Termux), so it can be browsed, edited, and copied directly from Files. Only the default workspace is exposed, protected by the system signature permission.

### Improved

- **Multiple reasoning blocks can stay open**: the current reasoning expands automatically; manually expanded historical blocks remain open, so several reasoning sections can be compared at once.
- **File viewer format limits**: only text/code files up to 1 MB open in the editor; binary, image, archive, Office/PDF files show a notice instead of being loaded. SAF workspaces are also read with a hard byte cap even when the provider does not report file size.

### Fixed

- Fixed the extra divider shown when the provider list is empty; only the "Add provider" entry remains.

### Compatibility

- The database schema is unchanged; the minimum supported version is still Android 8.0 (API 26).
- The system Files entry is protected by a signature permission and does not expose other workspaces or app data.

### Artifacts

| Artifact | Size | SHA-256 |
| --- | --- | --- |
| `app-debug.apk` | 19,249,443 | `1FE5CBDF411521DD7724DCBA8B49C9198E48036D531DA37456B61C678DA9DC7C` |
| `app-release.apk` (signed) | 2,256,591 | `C6A4C1C81851ED9F6C59383B71B2591FF04D328C57540BC131AA934B736971FF` |

- Signing: APK Signature Scheme v2, alias `droidagent`, RSA 4096
- Certificate SHA-256: `97:A4:5A:D3:67:77:DF:BA:54:2D:6A:36:E7:9D:56:84:9D:76:CC:72:29:27:77:34:D1:1A:86:D6:F7:BD:A6:F2`

### Verification

- Emulator checks: expanding multiple reasoning blocks, file format rejection and text file opening, and the system Files sidebar entry and default workspace browsing.
- `:app:testDebugUnitTest` (including file format tests) and `lintDebug` pass; Debug / Release builds succeed.
