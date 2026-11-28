package com.muzhou.droidagent

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.muzhou.droidagent.ui.DroidAgentRoot

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(com.muzhou.droidagent.data.AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        val container = (application as DroidAgentApp).container
        setContent {
            DroidAgentRoot(container)
        }
    }

    /**
     * 沉浸式系统栏按 Android 版本分两条路径：
     *
     * - Android 15（API 35）及以上：系统强制全面屏，直接使用官方 [enableEdgeToEdge]。
     * - Android 15 以下：手动三步
     *   1. 布局延伸：[WindowCompat.setDecorFitsSystemWindows] 关闭默认避让；
     *   2. 背景透明：状态栏/导航栏透明并关闭对比度强制；
     *   3. 内容避让：由 Compose 侧的 safeTopPadding() / safeBottomPadding() 完成。
     */
    @Suppress("DEPRECATION")
    private fun setupEdgeToEdge() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            enableEdgeToEdge()
            return
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.navigationBarDividerColor = Color.TRANSPARENT
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }
}
