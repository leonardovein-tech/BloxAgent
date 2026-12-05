package com.muzhou.droidagent.ui.drawer

import com.muzhou.droidagent.R
import com.muzhou.droidagent.data.SessionSearchHit
import com.muzhou.droidagent.data.isDefaultSessionTitle
import com.muzhou.droidagent.ui.chat.ChatUiState
import com.muzhou.droidagent.ui.components.CircleBackButton
import com.muzhou.droidagent.ui.components.SearchFieldSurface
import com.muzhou.droidagent.ui.safeBottomPadding
import com.muzhou.droidagent.ui.safeTopPadding
import com.muzhou.droidagent.ui.theme.DsTheme
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * 全屏搜索页：侧栏展开铺满后覆盖在最上层，负责输入、结果展示与返回。
 * 空白状态不展示历史内容，保持清爽。
 */
@Composable
fun SessionSearchOverlay(
    state: ChatUiState,
    onQueryChange: (String) -> Unit,
    onSelectSession: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DsTheme.colors
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    val dismissWithKeyboard = {
        keyboard?.hide()
        onDismiss()
    }

    BackHandler(onBack = dismissWithKeyboard)

    LaunchedEffect(Unit) {
        // 等侧栏展开动画结束后再聚焦，键盘弹出不会打断宽度动画。
        delay(300)
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.page)
            // 搜索页展开后拦截空白区域的点击，避免误触下层侧栏。
            .pointerInput(Unit) { detectTapGestures { } }
            .safeTopPadding()
            .safeBottomPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(width = 44.dp, height = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircleBackButton(onClick = dismissWithKeyboard)
            }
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
                    onValueChange = {
                        query = it
                        onQueryChange(it)
                    },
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
                                    stringResource(R.string.drawer_search_hint),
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
                if (query.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_clear),
                        tint = colors.textTertiary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                query = ""
                                onQueryChange("")
                            },
                    )
                }
            }
        }

        val defaultTitle = stringResource(R.string.vm_new_chat)
        if (query.isNotBlank()) {
            if (state.searchHits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.drawer_no_match),
                        fontSize = 12.sp,
                        color = colors.textTertiary,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 4.dp,
                        bottom = 12.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.searchHits, key = { it.sessionId }) { hit ->
                        SearchHitCard(
                            hit = hit,
                            query = query,
                            title = if (isDefaultSessionTitle(hit.title, defaultTitle)) defaultTitle
                            else hit.title,
                            onClick = {
                                keyboard?.hide()
                                onSelectSession(hit.sessionId)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHitCard(
    hit: SessionSearchHit,
    query: String,
    title: String,
    onClick: () -> Unit,
) {
    val colors = DsTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.layer)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
    ) {
        Text(
            text = highlight(
                query = query,
                text = title,
                baseColor = colors.textPrimary,
                accentColor = colors.brand,
                baseWeight = FontWeight.Medium,
            ),
            fontSize = 15.sp,
            lineHeight = 19.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val snippet = hit.snippet
        if (!snippet.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = highlight(
                    query = query,
                    text = snippet,
                    baseColor = colors.textSecondary,
                    accentColor = colors.brand,
                ),
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun highlight(
    query: String,
    text: String,
    baseColor: Color,
    accentColor: Color,
    baseWeight: FontWeight? = null,
): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = baseColor, fontWeight = baseWeight), 0, length)
        if (query.isBlank()) return@buildAnnotatedString
        var start = 0
        while (start < text.length) {
            val index = text.indexOf(query, start, ignoreCase = true)
            if (index < 0) break
            addStyle(
                SpanStyle(
                    color = accentColor,
                    background = accentColor.copy(alpha = 0.18f),
                    fontWeight = FontWeight.Medium,
                ),
                index,
                index + query.length,
            )
            start = index + query.length
        }
    }
}
