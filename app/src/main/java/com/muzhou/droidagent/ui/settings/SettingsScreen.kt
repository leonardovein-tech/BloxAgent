package com.muzhou.droidagent.ui.settings

import com.muzhou.droidagent.BuildConfig
import com.muzhou.droidagent.R
import com.muzhou.droidagent.agent.AgentMode
import com.muzhou.droidagent.agent.llm.ModelCatalog
import com.muzhou.droidagent.agent.PermissionMode
import com.muzhou.droidagent.agent.ReasoningEffort
import com.muzhou.droidagent.agent.mcp.McpServerConfig
import com.muzhou.droidagent.agent.mcp.McpServerState
import com.muzhou.droidagent.agent.mcp.McpToolProxy
import com.muzhou.droidagent.data.AppLocale
import com.muzhou.droidagent.data.AppSettings
import com.muzhou.droidagent.data.ModelProvider
import com.muzhou.droidagent.data.activeModelName
import com.muzhou.droidagent.data.activeProvider
import com.muzhou.droidagent.data.normalizeActiveProvider
import com.muzhou.droidagent.data.ThemeMode
import com.muzhou.droidagent.data.UpdateChecker
import com.muzhou.droidagent.data.UpdateInfo
import com.muzhou.droidagent.ui.components.CircleBackButton
import com.muzhou.droidagent.ui.components.MiuixSlider
import com.muzhou.droidagent.ui.components.SearchFieldSurface
import com.muzhou.droidagent.ui.components.MiuixTextField
import com.muzhou.droidagent.ui.components.MiuixWindowDialog
import com.muzhou.droidagent.ui.safeBottomPadding
import com.muzhou.droidagent.ui.safeTopPadding
import com.muzhou.droidagent.ui.theme.DsTheme
import android.content.pm.PackageManager
import android.app.Activity
import android.content.ContextWrapper
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    initialPage: String = "home",
    onBack: () -> Unit,
) {
    val colors = DsTheme.colors
    val startPage = remember(initialPage) { parseSettingsPage(initialPage) }
    val persisted by viewModel.settings.collectAsStateWithLifecycle()
    val servers by viewModel.mcpServers.collectAsStateWithLifecycle()
    val mcpStates by viewModel.mcpStates.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf(startPage) }
    var draft by remember { mutableStateOf(persisted) }
    var initialized by remember { mutableStateOf(false) }
    var advanced by remember { mutableStateOf(false) }
    var editingServer by remember { mutableStateOf<McpServerConfig?>(null) }
    var addServer by remember { mutableStateOf(false) }
    var showLicense by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var deleteTarget by remember { mutableStateOf<McpServerConfig?>(null) }
    var toolSearchOpen by rememberSaveable { mutableStateOf(false) }
    var toolQuery by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var language by remember { mutableStateOf(AppLocale.current(context)) }
    val termuxPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val next = draft.copy(termuxEnabled = true)
            draft = next
            viewModel.saveSettings(next, immediate = true)
        } else {
            scope.launch { snackbar.showSnackbar(context.getString(R.string.termux_permission_required)) }
        }
    }

    LaunchedEffect(persisted) {
        if (!initialized) {
            draft = persisted
            language = AppLocale.current(context)
            initialized = true
        }
    }

    LaunchedEffect(draft, initialized) {
        if (initialized && draft != persisted) {
            delay(300)
            viewModel.saveSettings(draft)
        }
    }

    fun goBack() {
        if (page == startPage && startPage != SettingsPage.HOME) {
            onBack()
        } else if (page == SettingsPage.HOME) {
            onBack()
        } else {
            page = SettingsPage.HOME
        }
    }
    BackHandler { goBack() }

    fun checkUpdate() {
        if (checkingUpdate) return
        checkingUpdate = true
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) { UpdateChecker.latest(BuildConfig.VERSION_NAME) }
            }
            checkingUpdate = false
            if (result.isSuccess) {
                val info = result.getOrNull()
                if (info == null) {
                    snackbar.showSnackbar(context.getString(R.string.up_to_date))
                } else {
                    updateInfo = info
                }
            } else {
                snackbar.showSnackbar(
                    context.getString(
                        R.string.update_check_failed,
                        result.exceptionOrNull()?.message.orEmpty(),
                    ),
                )
            }
        }
    }

    val pageBackground = colors.page

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .imePadding(),
    ) {
        Column(Modifier.fillMaxSize()) {
            if (page == SettingsPage.TOOLS) {
                ToolTopBar(
                    title = stringResource(R.string.nav_tools),
                    searchOpen = toolSearchOpen,
                    query = toolQuery,
                    onQueryChange = { toolQuery = it },
                    onToggleSearch = {
                        toolSearchOpen = !toolSearchOpen
                        if (!toolSearchOpen) toolQuery = ""
                    },
                    onBack = { goBack() },
                )
            } else {
                SettingsTopBar(
                    title = if (page == SettingsPage.HOME) stringResource(R.string.settings_title)
                    else stringResource(page.titleRes),
                    onBack = { goBack() },
                )
            }
            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = page,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } +
                                fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 4 } +
                                    fadeOut(tween(140)))
                        } else {
                            (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it } +
                                fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } +
                                    fadeOut(tween(140)))
                        }
                    },
                    label = "settingsPage",
                ) { current ->
                    when (current) {
                    SettingsPage.HOME -> SettingsHome(
                        model = draft.activeModelName(),
                        mcpSummary = stringResource(R.string.mcp_enabled_count, servers.count { it.enabled }),
                        toolsSummary = run {
                            val mcpNames = mcpStates
                                .filter { it.connected }
                                .flatMap { state ->
                                    state.tools.map { McpToolProxy.buildToolName(it.name) }
                                }
                            val names = ToolCatalog.all.map { it.name } + mcpNames
                            stringResource(
                                R.string.tools_available_count,
                                names.count { it !in draft.disabledTools },
                                names.size,
                            )
                        },
                        theme = stringResource(themeLabelRes(draft.theme)),
                        languageTag = language,
                        version = "v${BuildConfig.VERSION_NAME}",
                        onOpen = { page = it },
                    )
                    SettingsPage.MODEL -> ModelSettingsPage(
                        draft = draft,
                        onChange = { draft = it },
                        advanced = advanced,
                        onToggleAdvanced = { advanced = !advanced },
                    )
                    SettingsPage.PERMISSION -> PermissionSettingsPage(
                        draft = draft,
                        onChange = { draft = it },
                        onTermuxChange = { enabled ->
                            if (!enabled) {
                                draft = draft.copy(termuxEnabled = false)
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    TERMUX_PERMISSION,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    draft = draft.copy(termuxEnabled = true)
                                } else {
                                    termuxPermission.launch(TERMUX_PERMISSION)
                                }
                            }
                        },
                    )
                    SettingsPage.TOOLS -> ToolSettingsPage(
                        disabledTools = draft.disabledTools,
                        mcpStates = mcpStates,
                        query = toolQuery,
                        searchOpen = toolSearchOpen,
                        showHint = !draft.toolHintDismissed,
                        onDismissHint = { draft = draft.copy(toolHintDismissed = true) },
                        onToggle = { name, enabled ->
                            draft = draft.copy(
                                disabledTools = if (enabled) draft.disabledTools - name
                                else draft.disabledTools + name,
                            )
                        },
                    )
                    SettingsPage.MCP -> McpSettingsPage(
                        servers = servers,
                        states = mcpStates,
                        onReconnect = { viewModel.reloadMcp() },
                        onToggle = { server, enabled -> viewModel.setMcpEnabled(server, enabled) },
                        onEdit = { editingServer = it },
                        onDelete = { deleteTarget = it },
                        onAdd = { addServer = true },
                    )
                    SettingsPage.APPEARANCE -> AppearanceSettingsPage(
                        theme = draft.theme,
                        onSelect = { mode ->
                            val next = draft.copy(theme = mode)
                            draft = next
                            viewModel.saveSettings(next, immediate = true)
                        },
                    )
                    SettingsPage.LANGUAGE -> LanguageSettingsPage(
                        language = language,
                        onSelect = { tag ->
                            AppLocale.save(context, tag)
                            language = tag
                            context.findActivity()?.recreate()
                        },
                    )
                    SettingsPage.ABOUT -> AboutSettingsPage(
                        onShowLicense = { showLicense = true },
                        onOpenUrl = { uriHandler.openUri(it) },
                        checkingUpdate = checkingUpdate,
                        onCheckUpdate = { checkUpdate() },
                    )
                }
            }
        }
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
        )
    }

    if (addServer || editingServer != null) {
        McpEditDialog(
            existing = editingServer,
            onDismiss = {
                addServer = false
                editingServer = null
            },
            onSave = { server ->
                viewModel.saveMcp(server)
                addServer = false
                editingServer = null
            },
        )
    }

    deleteTarget?.let { server ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_mcp_title)) },
            text = { Text(stringResource(R.string.delete_mcp_message, server.name)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMcp(server.id)
                    deleteTarget = null
                }) { Text(stringResource(R.string.action_delete), color = colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    if (showLicense) {
        MiuixWindowDialog(
            title = "MIT License",
            onDismissRequest = { showLicense = false },
            dismissText = null,
            confirmText = stringResource(R.string.action_close),
            onConfirm = { showLicense = false },
        ) {
            Text(
                LICENSE_TEXT,
                fontSize = 10.5.sp,
                lineHeight = 16.sp,
                fontFamily = FontFamily.Monospace,
                color = colors.textSecondary,
            )
        }
    }

    updateInfo?.let { info ->
        MiuixWindowDialog(
            title = stringResource(R.string.update_title),
            onDismissRequest = { updateInfo = null },
            dismissText = stringResource(R.string.update_later),
            confirmText = stringResource(R.string.update_download),
            onConfirm = {
                runCatching { uriHandler.openUri(info.pageUrl) }
                updateInfo = null
            },
        ) {
            Text(
                "v${info.version}",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.brand,
            )
            Text(
                stringResource(R.string.current_version, BuildConfig.VERSION_NAME.substringBefore('-')),
                fontSize = 11.sp,
                color = colors.textTertiary,
            )
            val title = info.title.trim()
            val redundantTitle = title.equals(info.version, ignoreCase = true) ||
                title.equals("v${info.version}", ignoreCase = true)
            if (title.isNotBlank() && !redundantTitle) {
                Spacer(Modifier.size(8.dp))
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                )
            }
            Spacer(Modifier.size(10.dp))
            val notes = info.notes
                .replace("**", "")
                .replace("`", "")
                .replace(Regex("(?m)^#{1,6}\\s*"), "")
                .trim()
            Text(
                notes.ifBlank { stringResource(R.string.no_release_notes) },
                fontSize = 11.5.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary,
            )
        }
    }
}

private enum class SettingsPage(@StringRes val titleRes: Int) {
    HOME(R.string.settings_title),
    MODEL(R.string.nav_model),
    PERMISSION(R.string.nav_agent),
    TOOLS(R.string.nav_tools),
    MCP(R.string.nav_mcp),
    APPEARANCE(R.string.nav_appearance),
    LANGUAGE(R.string.nav_language),
    ABOUT(R.string.nav_about),
}

private fun parseSettingsPage(raw: String?): SettingsPage = when (raw?.lowercase()) {
    "model" -> SettingsPage.MODEL
    "permission" -> SettingsPage.PERMISSION
    "tools" -> SettingsPage.TOOLS
    "mcp" -> SettingsPage.MCP
    "appearance" -> SettingsPage.APPEARANCE
    "language" -> SettingsPage.LANGUAGE
    "about" -> SettingsPage.ABOUT
    else -> SettingsPage.HOME
}

@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    val colors = DsTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .safeTopPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .height(44.dp),
    ) {
        Box(Modifier.align(Alignment.CenterStart)) {
            CircleBackButton(onClick = onBack)
        }
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun ToolTopBar(
    title: String,
    searchOpen: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = DsTheme.colors
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchOpen) {
        if (searchOpen) {
            focusRequester.requestFocus()
            keyboard?.show()
        } else {
            keyboard?.hide()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .safeTopPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .height(44.dp),
    ) {
        Box(Modifier.align(Alignment.CenterStart)) {
            CircleBackButton(
                onClick = {
                    if (searchOpen) onToggleSearch() else onBack()
                },
            )
        }
        AnimatedContent(
            targetState = searchOpen,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInHorizontally(tween(240)) { it / 8 }) togetherWith
                    (fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -it / 8 })
            },
            modifier = Modifier.fillMaxSize(),
            label = "toolSearchBar",
        ) { open ->
            if (open) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 42.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SearchFieldSurface(modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = colors.textTertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = colors.textPrimary,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                            cursorBrush = SolidColor(colors.brand),
                            decorationBox = { inner ->
                                Box(
                                    Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            stringResource(R.string.search_placeholder),
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = colors.textTertiary,
                                            maxLines = 1,
                                            style = TextStyle(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                            ),
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                    IconButton(onClick = onToggleSearch) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                Box(Modifier.fillMaxSize()) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.search_tools),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHome(
    model: String,
    mcpSummary: String,
    toolsSummary: String,
    theme: String,
    languageTag: String,
    version: String,
    onOpen: (SettingsPage) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.section_model))
        SettingsGroup {
            SettingsNavRow(
                Icons.Outlined.Tune,
                stringResource(R.string.nav_model),
                model.ifBlank { stringResource(R.string.not_configured) },
            ) {
                onOpen(SettingsPage.MODEL)
            }
        }
        SectionLabel(stringResource(R.string.section_agent))
        SettingsGroup {
            SettingsNavRow(Icons.Outlined.Lock, stringResource(R.string.nav_agent), "") {
                onOpen(SettingsPage.PERMISSION)
            }
            SettingsNavRow(Icons.Outlined.Build, stringResource(R.string.nav_tools), toolsSummary) {
                onOpen(SettingsPage.TOOLS)
            }
            SettingsNavRow(Icons.Outlined.Extension, stringResource(R.string.nav_mcp), mcpSummary) {
                onOpen(SettingsPage.MCP)
            }
        }
        SectionLabel(stringResource(R.string.section_app))
        SettingsGroup {
            SettingsNavRow(Icons.Outlined.Palette, stringResource(R.string.nav_appearance), theme) {
                onOpen(SettingsPage.APPEARANCE)
            }
            SettingsNavRow(
                Icons.Outlined.Language,
                stringResource(R.string.nav_language),
                stringResource(languageLabelRes(languageTag)),
            ) {
                onOpen(SettingsPage.LANGUAGE)
            }
        }
        SectionLabel(stringResource(R.string.section_about))
        SettingsGroup {
            SettingsNavRow(Icons.Outlined.Info, stringResource(R.string.nav_about), version) {
                onOpen(SettingsPage.ABOUT)
            }
        }
    }
}

@Composable
private fun ModelSettingsPage(
    draft: AppSettings,
    onChange: (AppSettings) -> Unit,
    advanced: Boolean,
    onToggleAdvanced: () -> Unit,
) {
    val colors = DsTheme.colors
    var showModelPicker by remember { mutableStateOf(false) }
    var editingProvider by remember { mutableStateOf<ModelProvider?>(null) }
    var creatingProvider by remember { mutableStateOf(false) }
    var providerToDelete by remember { mutableStateOf<ModelProvider?>(null) }
    // providerId -> (true = 连接成功, false = 连接失败, 缺失 = 检测中)
    var providerStatus by remember { mutableStateOf<Map<String, Boolean?>>(emptyMap()) }

    LaunchedEffect(draft.providers) {
        providerStatus = emptyMap()
        draft.providers.filter { it.enabled }.forEach { provider ->
            launch {
                val ok = runCatching {
                    withContext(Dispatchers.IO) {
                        ModelCatalog.fetchModels(provider.baseUrl, provider.apiKey, draft.extraHeaders)
                    }
                }.isSuccess
                providerStatus = providerStatus + (provider.id to ok)
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        val activeProvider = draft.activeProvider()
        val activeModel = draft.activeModelName()
        val hasModel = activeModel.isNotBlank()

        SectionLabel(stringResource(R.string.section_current_model))
        SettingsGroup(padding = 6.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showModelPicker = true }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (hasModel) activeModel
                        else stringResource(R.string.model_unavailable),
                        fontSize = 13.sp,
                        color = if (hasModel) colors.textPrimary else colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when {
                            activeProvider != null -> activeProvider.name
                            draft.providers.isEmpty() -> stringResource(R.string.provider_empty)
                            else -> stringResource(R.string.provider_all_disabled)
                        },
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (!hasModel) {
            Text(
                text = stringResource(R.string.model_unavailable_hint),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = colors.warning,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
            )
        }

        SectionLabel(stringResource(R.string.section_providers))
        SettingsGroup(padding = 2.dp) {
            draft.providers.forEachIndexed { index, provider ->
                if (index > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .height(1.dp)
                            .background(colors.border),
                    )
                }
                ProviderRow(
                    provider = provider,
                    enabled = provider.enabled,
                    status = providerStatus[provider.id],
                    onToggle = { enabled ->
                        val providers = draft.providers.map {
                            if (it.id == provider.id) it.copy(enabled = enabled) else it
                        }
                        onChange(
                            draft.copy(providers = providers).normalizeActiveProvider(),
                        )
                    },
                    onEdit = { editingProvider = provider },
                    onDelete = { providerToDelete = provider },
                )
            }
            if (draft.providers.isNotEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .height(1.dp)
                        .background(colors.border),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { creatingProvider = true }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    tint = colors.brand,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.provider_add),
                    fontSize = 13.sp,
                    color = colors.brand,
                )
            }
        }

        SectionLabel(stringResource(R.string.reasoning_effort))
        SettingsGroup(padding = 14.dp) {
            val selectedBackground = if (colors.dark) Color.White.copy(alpha = 0.14f) else colors.layer
            val selectedIndex = ReasoningEffort.entries.indexOf(draft.reasoningEffort).coerceAtLeast(0)
            val animatedIndex by animateFloatAsState(
                targetValue = selectedIndex.toFloat(),
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "reasoningEffort",
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.card)
                    .padding(3.dp),
            ) {
                val segmentWidth = maxWidth / ReasoningEffort.entries.size
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = segmentWidth.toPx() * animatedIndex
                        }
                        .width(segmentWidth)
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(selectedBackground),
                )
                Row(Modifier.fillMaxSize()) {
                    ReasoningEffort.entries.forEach { effort ->
                        val selected = draft.reasoningEffort == effort
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clickable { onChange(draft.copy(reasoningEffort = effort)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = effort.label,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                color = if (selected) colors.textPrimary else colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
        SectionLabel(stringResource(R.string.advanced))
        SettingsGroup(padding = 14.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleAdvanced),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.advanced_settings),
                    fontSize = 13.sp,
                    color = DsTheme.colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    if (advanced) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = DsTheme.colors.textTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (advanced) {
                Text(
                    "${stringResource(R.string.temperature)}: ${"%.2f".format(draft.temperature)}",
                    fontSize = 12.sp,
                    color = DsTheme.colors.textSecondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
                MiuixSlider(
                    value = draft.temperature.toFloat(),
                    onValueChange = { onChange(draft.copy(temperature = it.toDouble())) },
                    valueRange = 0f..2f,
                    steps = 19,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                SettingsField(
                    label = stringResource(R.string.max_output_tokens),
                    value = draft.maxTokens.toString(),
                    onValueChange = { onChange(draft.copy(maxTokens = it.toIntOrNull() ?: 0)) },
                    keyboardType = KeyboardType.Number,
                )
                SettingsField(
                    label = stringResource(R.string.context_window_tokens),
                    value = draft.contextWindow.toString(),
                    onValueChange = { onChange(draft.copy(contextWindow = it.toIntOrNull() ?: 64000)) },
                    keyboardType = KeyboardType.Number,
                )
                SettingsField(
                    label = stringResource(R.string.max_tool_rounds),
                    value = draft.maxIterations.toString(),
                    onValueChange = { onChange(draft.copy(maxIterations = it.toIntOrNull() ?: 40)) },
                    keyboardType = KeyboardType.Number,
                )
                SettingsField(
                    label = stringResource(R.string.custom_headers),
                    value = headersToText(draft.extraHeaders),
                    onValueChange = { onChange(draft.copy(extraHeaders = textToHeaders(it))) },
                    minLines = 3,
                )
            }
        }
    }

    if (showModelPicker) {
        ModelPickerDialog(
            providers = draft.providers.filter { it.enabled && it.models.isNotEmpty() },
            activeProviderId = draft.activeProviderId,
            activeModel = draft.activeModelName(),
            onSelect = { providerId, model ->
                onChange(draft.copy(activeProviderId = providerId, activeModel = model))
            },
            onDismissRequest = { showModelPicker = false },
        )
    }

    val editing = editingProvider
    if (creatingProvider || editing != null) {
        ProviderEditorDialog(
            initial = editing,
            otherNames = draft.providers.filter { it.id != editing?.id }.map { it.name },
            extraHeaders = draft.extraHeaders,
            onSave = { provider ->
                val providers = if (draft.providers.any { it.id == provider.id }) {
                    draft.providers.map { if (it.id == provider.id) provider else it }
                } else {
                    draft.providers + provider
                }
                onChange(draft.copy(providers = providers).normalizeActiveProvider())
                editingProvider = null
                creatingProvider = false
            },
            onDismissRequest = {
                editingProvider = null
                creatingProvider = false
            },
        )
    }

    providerToDelete?.let { target ->
        MiuixWindowDialog(
            title = stringResource(R.string.provider_delete),
            confirmText = stringResource(R.string.action_delete),
            onConfirm = {
                val providers = draft.providers.filterNot { it.id == target.id }
                onChange(draft.copy(providers = providers).normalizeActiveProvider())
                providerToDelete = null
            },
            dismissText = stringResource(R.string.action_cancel),
            onDismissRequest = { providerToDelete = null },
        ) {
            Text(
                stringResource(R.string.provider_delete_confirm),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = DsTheme.colors.textSecondary,
            )
        }
    }
}

@Composable
private fun ProviderRow(
    provider: ModelProvider,
    enabled: Boolean,
    status: Boolean?,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = DsTheme.colors
    val statusColor = when {
        !enabled -> colors.textTertiary
        status == true -> colors.success
        status == false -> colors.danger
        else -> colors.textTertiary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(statusColor),
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                provider.name,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.provider_row_summary,
                    provider.models.size,
                    provider.baseUrl,
                ),
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = colors.textTertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.action_edit),
                tint = colors.textTertiary,
                modifier = Modifier.size(15.dp),
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.action_delete),
                tint = colors.textTertiary,
                modifier = Modifier.size(15.dp),
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.padding(end = 4.dp),
        )
    }
}

@Composable
private fun PermissionSettingsPage(
    draft: AppSettings,
    onChange: (AppSettings) -> Unit,
    onTermuxChange: (Boolean) -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.agent_mode))
        SettingsGroup(padding = 6.dp) {
            AgentMode.entries.forEach { mode ->
                AgentModeRow(
                    mode = mode,
                    selected = draft.agentMode == mode,
                    onClick = { onChange(draft.copy(agentMode = mode)) },
                )
            }
        }
        SectionLabel(stringResource(R.string.permission))
        SettingsGroup(padding = 6.dp) {
            PermissionMode.entries.forEach { mode ->
                PermissionRow(
                    mode = mode,
                    selected = draft.permissionMode == mode,
                    onClick = { onChange(draft.copy(permissionMode = mode)) },
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .height(1.dp)
                    .background(colors.border),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.termux_shell),
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = draft.termuxEnabled, onCheckedChange = onTermuxChange)
            }
        }
        SectionLabel(stringResource(R.string.section_subagents))
        SettingsGroup(padding = 6.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.parallel_subagents),
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                    )
                    Text(
                        stringResource(R.string.parallel_subagents_desc),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = colors.textTertiary,
                    )
                }
                Switch(
                    checked = draft.parallelSubAgents,
                    onCheckedChange = { onChange(draft.copy(parallelSubAgents = it)) },
                )
            }
            if (draft.parallelSubAgents) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .height(1.dp)
                        .background(colors.border),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.parallel_limit),
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            onChange(
                                draft.copy(
                                    maxParallelSubAgents = (draft.maxParallelSubAgents - 1).coerceAtLeast(1),
                                ),
                            )
                        },
                        enabled = draft.maxParallelSubAgents > 1,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Remove,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = draft.maxParallelSubAgents.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(34.dp),
                    )
                    IconButton(
                        onClick = {
                            onChange(
                                draft.copy(
                                    maxParallelSubAgents = draft.maxParallelSubAgents + 1,
                                ),
                            )
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.parallel_limit_hint),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
                )
            }
        }
        SectionLabel(stringResource(R.string.section_search_extra))
        SettingsGroup(padding = 14.dp) {
            SettingsField(
                label = stringResource(R.string.tavily_key),
                value = draft.tavilyApiKey,
                onValueChange = { onChange(draft.copy(tavilyApiKey = it.trim())) },
                placeholder = "tvly-…",
                visualTransformation = PasswordVisualTransformation(),
            )
            SettingsField(
                label = stringResource(R.string.system_extra),
                value = draft.systemExtra,
                onValueChange = { onChange(draft.copy(systemExtra = it)) },
                minLines = 3,
            )
        }
    }
}

@Composable
private fun ToolSettingsPage(
    disabledTools: Set<String>,
    mcpStates: List<McpServerState>,
    query: String,
    searchOpen: Boolean,
    showHint: Boolean,
    onDismissHint: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
) {
    val colors = DsTheme.colors
    val connectedMcp = mcpStates.filter { it.connected && it.tools.isNotEmpty() }
    val keyword = query.trim()
    fun matches(vararg fields: String?): Boolean =
        keyword.isBlank() || fields.any { it?.contains(keyword, ignoreCase = true) == true }

    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .safeBottomPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 6.dp),
        ) {
            ToolHintHost(
                visible = showHint && !searchOpen,
                onDismiss = onDismissHint,
            )
            var hasResult = false
            ToolCatalog.groups.forEach { group ->
                val tools = group.tools.filter {
                    matches(stringResource(it.labelRes), it.name, stringResource(it.descriptionRes))
                }
                if (tools.isEmpty()) return@forEach
                hasResult = true
                SectionLabel(stringResource(group.titleRes))
                SettingsGroup(padding = 2.dp) {
                    tools.forEachIndexed { index, tool ->
                        if (index > 0) ToolDivider()
                        ToolToggleRow(
                            label = stringResource(tool.labelRes),
                            name = tool.name,
                            description = stringResource(tool.descriptionRes),
                            enabled = tool.name !in disabledTools,
                            keyword = keyword,
                            onToggle = { onToggle(tool.name, it) },
                        )
                    }
                }
            }
            connectedMcp.forEach { state ->
                val tools = state.tools.filter { tool ->
                    matches(
                        tool.title,
                        tool.name,
                        McpToolProxy.buildToolName(tool.name),
                        tool.description,
                    )
                }
                if (tools.isEmpty()) return@forEach
                hasResult = true
                SectionLabel("MCP 路 ${state.config.name}")
                SettingsGroup(padding = 2.dp) {
                    tools.forEachIndexed { index, tool ->
                        if (index > 0) ToolDivider()
                        val callableName = McpToolProxy.buildToolName(tool.name)
                        ToolToggleRow(
                            label = tool.title?.takeIf { it.isNotBlank() } ?: tool.name,
                            name = callableName,
                            description = tool.description?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.mcp_tool_fallback, tool.name),
                            enabled = callableName !in disabledTools,
                            isMcp = true,
                            keyword = keyword,
                            onToggle = { onToggle(callableName, it) },
                        )
                    }
                }
            }
            if (keyword.isNotBlank() && !hasResult) {
                Text(
                    stringResource(R.string.no_matching_tools),
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun ToolHintHost(
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(260), expandFrom = Alignment.Top) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(220), shrinkTowards = Alignment.Top) + fadeOut(tween(160)),
    ) {
        ToolHintBanner(
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun ToolHintBanner(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
) {
    val colors = DsTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.brandSoft)
            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.tools_hint),
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
            color = colors.brand,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = stringResource(R.string.dismiss_hint),
                tint = colors.brand.copy(alpha = 0.8f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

private fun highlightMatches(text: String, keyword: String, color: Color): AnnotatedString {
    if (keyword.isBlank()) return AnnotatedString(text)
    val lowerText = text.lowercase()
    val lowerKey = keyword.lowercase()
    if (lowerKey.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        var start = lowerText.indexOf(lowerKey)
        while (start >= 0) {
            addStyle(SpanStyle(color = color), start, start + lowerKey.length)
            start = lowerText.indexOf(lowerKey, start + lowerKey.length)
        }
    }
}

@Composable
private fun ToolDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .height(1.dp)
            .background(DsTheme.colors.border),
    )
}

@Composable
private fun McpBadge() {
    val colors = DsTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(3.dp))
            .padding(horizontal = 3.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "MCP",
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textTertiary,
        )
    }
}

@Composable
private fun ToolToggleRow(
    label: String,
    name: String,
    description: String,
    enabled: Boolean,
    isMcp: Boolean = false,
    keyword: String = "",
    onToggle: (Boolean) -> Unit,
) {
    val colors = DsTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!enabled) }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = highlightMatches(label, keyword, colors.brand),
                    fontSize = 13.sp,
                    color = if (enabled) colors.textPrimary else colors.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isMcp) {
                    Spacer(Modifier.width(5.dp))
                    McpBadge()
                }
            }
            Text(
                text = highlightMatches(name, keyword, colors.brand),
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                fontFamily = FontFamily.Monospace,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = highlightMatches(description, keyword, colors.brand),
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = enabled, onCheckedChange = onToggle)
    }
}

@Composable
private fun McpSettingsPage(
    servers: List<McpServerConfig>,
    states: List<McpServerState>,
    onReconnect: () -> Unit,
    onToggle: (McpServerConfig, Boolean) -> Unit,
    onEdit: (McpServerConfig) -> Unit,
    onDelete: (McpServerConfig) -> Unit,
    onAdd: () -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.section_servers))
        SettingsGroup(padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.mcp_enabled_streamable, servers.count { it.enabled }),
                    fontSize = 11.sp,
                    color = colors.textTertiary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onReconnect, contentPadding = PaddingValues(horizontal = 6.dp)) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.reconnect), fontSize = 11.sp)
                }
            }
            if (servers.isEmpty()) {
                Text(
                    stringResource(R.string.no_mcp_servers),
                    fontSize = 11.sp,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            servers.forEach { server ->
                Spacer(Modifier.height(6.dp))
                McpServerRow(
                    server = server,
                    state = states.firstOrNull { it.config.id == server.id },
                    onToggle = { onToggle(server, it) },
                    onEdit = { onEdit(server) },
                    onDelete = { onDelete(server) },
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .border(1.dp, colors.border, RoundedCornerShape(9.dp))
                    .clickable(onClick = onAdd)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = colors.brand, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_mcp_server), fontSize = 12.sp, color = colors.brand)
            }
        }
    }
}

@Composable
private fun AppearanceSettingsPage(
    theme: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.theme))
        SettingsGroup {
            ThemeMode.entries.forEach { mode ->
                val (icon, labelRes) = when (mode) {
                    ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto to R.string.theme_system
                    ThemeMode.LIGHT -> Icons.Outlined.LightMode to R.string.theme_light
                    ThemeMode.DARK -> Icons.Outlined.DarkMode to R.string.theme_dark
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(mode) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(
                        stringResource(labelRes),
                        fontSize = 14.sp,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (theme == mode) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageSettingsPage(
    language: String,
    onSelect: (String) -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.language))
        SettingsGroup {
            listOf(
                AppLocale.SYSTEM to R.string.language_system,
                AppLocale.CHINESE to R.string.language_zh,
                AppLocale.ENGLISH to R.string.language_en,
            ).forEach { (tag, labelRes) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(tag) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(labelRes),
                        fontSize = 14.sp,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (language == tag) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutSettingsPage(
    onShowLicense: () -> Unit,
    onOpenUrl: (String) -> Unit,
    checkingUpdate: Boolean,
    onCheckUpdate: () -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeBottomPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
    ) {
        SectionLabel(stringResource(R.string.section_app))
        SettingsGroup {
            SettingsNavRow(
                Icons.Outlined.Info,
                stringResource(R.string.version),
                if (checkingUpdate) stringResource(R.string.checking) else "v${BuildConfig.VERSION_NAME}",
            ) {
                onCheckUpdate()
            }
            SettingsNavRow(Icons.Outlined.Description, stringResource(R.string.licenses), "MIT") { onShowLicense() }
        }
        SectionLabel(stringResource(R.string.section_project))
        SettingsGroup {
            SettingsNavRow(Icons.Outlined.Link, stringResource(R.string.github_repo), "muzhou07/DroidAgent") {
                onOpenUrl("https://github.com/muzhou07/DroidAgent")
            }
            SettingsNavRow(Icons.Outlined.Link, stringResource(R.string.author), "muzhou07") {
                onOpenUrl("https://github.com/muzhou07")
            }
        }
        SectionLabel(stringResource(R.string.section_references))
        SettingsGroup {
            SettingsNavRow(Icons.Outlined.Link, "DeepSeek chat-demo", stringResource(R.string.ref_ui)) {
                onOpenUrl("https://github.com/deepseek-ai/chat-demo")
            }
            SettingsNavRow(Icons.Outlined.Link, "DeepSeek Harness", stringResource(R.string.ref_arch)) {
                onOpenUrl("https://github.com/deepseek-ai/deepseek-harness")
            }
            SettingsNavRow(Icons.Outlined.Link, "Miuix", stringResource(R.string.ref_style)) {
                onOpenUrl("https://github.com/compose-miuix-ui/miuix")
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = DsTheme.colors.textTertiary,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 7.dp),
    )
}

@Composable
private fun SettingsGroup(
    padding: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DsTheme.colors.layer)
            .padding(padding),
        content = content,
    )
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    summary: String = "",
    onClick: () -> Unit,
) {
    val colors = DsTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (summary.isNotBlank()) {
            Text(
                text = summary,
                fontSize = 12.5.sp,
                color = colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    minLines: Int = 1,
    trailing: (@Composable () -> Unit)? = null,
) {
    MiuixTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        trailing = trailing,
    )
}

@Composable
private fun AgentModeRow(mode: AgentMode, selected: Boolean, onClick: () -> Unit) {
    val colors = DsTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.brandSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (mode == AgentMode.PLAN) Icons.Outlined.Map else Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = if (selected) colors.brand else colors.textSecondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            mode.label,
            fontSize = 13.sp,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun PermissionRow(mode: PermissionMode, selected: Boolean, onClick: () -> Unit) {
    val colors = DsTheme.colors
    val titleRes = when (mode) {
        PermissionMode.ASK -> R.string.permission_ask
        PermissionMode.AUTO -> R.string.permission_auto
        PermissionMode.READ_ONLY -> R.string.permission_read_only
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.brandSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(15.dp)
                .clip(CircleShape)
                .border(1.5.dp, if (selected) colors.brand else colors.borderStrong, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.brand),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(titleRes),
            fontSize = 13.sp,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun McpServerRow(
    server: McpServerConfig,
    state: McpServerState?,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = DsTheme.colors
    val statusColor = when {
        !server.enabled -> colors.textTertiary
        state?.connected == true -> colors.success
        state?.error != null -> colors.danger
        else -> colors.warning
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.card)
            .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(statusColor),
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(server.name, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary, maxLines = 1)
            Text(
                text = when {
                    !server.enabled -> stringResource(R.string.mcp_status_disabled)
                    state?.connected == true -> stringResource(
                        R.string.mcp_status_connected,
                        state.tools.size,
                        server.url,
                    )
                    state?.error != null -> stringResource(R.string.mcp_status_error, state.error.orEmpty())
                    else -> stringResource(R.string.mcp_status_connecting, server.url)
                },
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = if (state?.error != null && server.enabled) colors.danger else colors.textTertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.action_edit),
                tint = colors.textTertiary,
                modifier = Modifier.size(15.dp),
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.action_delete),
                tint = colors.textTertiary,
                modifier = Modifier.size(15.dp),
            )
        }
        Switch(
            checked = server.enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.padding(end = 4.dp),
        )
    }
}

@Composable
private fun McpEditDialog(
    existing: McpServerConfig?,
    onDismiss: () -> Unit,
    onSave: (McpServerConfig) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var url by remember { mutableStateOf(existing?.url ?: "") }
    var headers by remember { mutableStateOf(existing?.headers?.let(::headersToText).orEmpty()) }
    val enabled = existing?.enabled ?: true
    var error by remember { mutableStateOf<String?>(null) }
    val colors = DsTheme.colors
    val nameUrlEmpty = stringResource(R.string.mcp_name_url_empty)
    val urlScheme = stringResource(R.string.mcp_url_scheme)

    fun save() {
        val trimmedUrl = url.trim()
        if (name.isBlank() || trimmedUrl.isBlank()) {
            error = nameUrlEmpty
            return
        }
        if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
            error = urlScheme
            return
        }
        onSave(
            McpServerConfig(
                id = existing?.id ?: "mcp_" + java.util.UUID.randomUUID().toString().take(8),
                name = name.trim(),
                url = trimmedUrl,
                headers = textToHeaders(headers),
                enabled = enabled,
                transport = "http",
            ),
        )
    }

    MiuixWindowDialog(
        title = stringResource(if (existing == null) R.string.add_mcp_title else R.string.edit_mcp_title),
        onDismissRequest = onDismiss,
        dismissText = stringResource(R.string.action_cancel),
        confirmText = stringResource(R.string.action_save),
        onConfirm = { save() },
    ) {
        SettingsField(stringResource(R.string.name_label), name, { name = it }, placeholder = "GitHub MCP")
        SettingsField(
            stringResource(R.string.server_url),
            url,
            { url = it },
            placeholder = "https://example.com/mcp",
            keyboardType = KeyboardType.Uri,
        )
        SettingsField(
            stringResource(R.string.headers_label),
            headers,
            { headers = it },
            placeholder = "Authorization: Bearer …",
            minLines = 3,
        )
        error?.let {
            Spacer(Modifier.size(6.dp))
            Text(it, fontSize = 11.sp, color = colors.danger)
        }
    }
}

private fun themeLabelRes(mode: ThemeMode): Int = when (mode) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

private fun languageLabelRes(tag: String): Int = when (tag) {
    AppLocale.CHINESE -> R.string.language_zh
    AppLocale.ENGLISH -> R.string.language_en
    else -> R.string.language_system
}

private fun android.content.Context.findActivity(): Activity? {
    var ctx: android.content.Context = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun headersToText(headers: Map<String, String>): String =
    headers.entries.joinToString("\n") { "${it.key}: ${it.value}" }

private const val TERMUX_PERMISSION = "com.termux.permission.RUN_COMMAND"

private fun textToHeaders(text: String): Map<String, String> {
    val result = LinkedHashMap<String, String>()
    text.lines().forEach { line ->
        val index = line.indexOf(':')
        if (index > 0) {
            val key = line.substring(0, index).trim()
            val value = line.substring(index + 1).trim()
            if (key.isNotEmpty()) result[key] = value
        }
    }
    return result
}

private const val LICENSE_TEXT = """MIT License

Copyright (c) 2026 muzhou07

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

---

Third-party notices:
- DeepSeek chat-demo (MIT) - UI design inspiration and interaction reference.
- DeepSeek Harness (MIT) - agent architecture reference.
- Miuix (Apache-2.0) - menu, input and slider style reference.
- OkHttp, kotlinx.serialization, Jsoup, AndroidX (Apache-2.0)."""
