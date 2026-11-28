package com.muzhou.droidagent.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/**
 * 底部安全区。部分国产 ROM 在全面屏手势下把 navigationBars 报告为 0，
 * 只有 systemGestures 带有手势条高度，这里取并集；三键导航时 navigationBars 更大，不受影响。
 */
@Composable
private fun safeBottomInsets(): WindowInsets = WindowInsets.navigationBars
    .union(WindowInsets.systemGestures)
    .only(WindowInsetsSides.Bottom)

/** 顶部安全区：状态栏 + 刘海/挖孔。 */
@Composable
private fun safeTopInsets(): WindowInsets = WindowInsets.statusBars
    .union(WindowInsets.displayCutout)
    .only(WindowInsetsSides.Top)

@Composable
fun Modifier.safeBottomPadding(): Modifier = windowInsetsPadding(safeBottomInsets())

@Composable
fun Modifier.safeTopPadding(): Modifier = windowInsetsPadding(safeTopInsets())

/**
 * 底部安全区高度。用于 LazyColumn 的 contentPadding：
 * 列表内容可以延伸到导航条下方，最后一项能滚动到导航条上方。
 */
@Composable
fun safeBottomInset(): Dp = safeBottomInsets().asPaddingValues().calculateBottomPadding()
