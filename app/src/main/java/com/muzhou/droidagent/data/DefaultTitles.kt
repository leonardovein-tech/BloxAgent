package com.muzhou.droidagent.data

/** 1.0.x 按当年界面语言写入的默认会话标题。 */
private val legacyDefaultTitles = setOf("新对话", "New chat")

/** 标题是否仍是默认值（空、旧版本默认标题或当前语言的默认标题）。 */
fun isDefaultSessionTitle(title: String?, localizedDefault: String): Boolean =
    title.isNullOrBlank() || title in legacyDefaultTitles || title == localizedDefault

/** 旧版本默认标题 + 当前语言默认标题，用于迁移与空草稿清理。 */
fun defaultSessionTitles(localizedDefault: String): List<String> =
    (legacyDefaultTitles + localizedDefault).toList()
