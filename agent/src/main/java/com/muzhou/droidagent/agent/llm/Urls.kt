package com.muzhou.droidagent.agent.llm

/**
 * 规范化 Base URL：
 * - 已带 http/https（含大小写）保持不变；
 * - 以 // 开头时补 https；
 * - 直接填写域名/路径时自动补 https://。
 */
fun normalizeBaseUrl(raw: String): String {
    val value = raw.trim()
    if (value.isEmpty()) return value
    return when {
        value.startsWith("http://", ignoreCase = true) -> value
        value.startsWith("https://", ignoreCase = true) -> value
        value.startsWith("//") -> "https:$value"
        else -> "https://$value"
    }
}

/** https 失败时用于回退的 http 地址；非 https 返回 null。 */
fun httpFallbackUrl(raw: String): String? {
    val value = raw.trim()
    if (!value.startsWith("https://", ignoreCase = true)) return null
    return "http://" + value.substring("https://".length)
}
