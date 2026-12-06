package com.muzhou.droidagent.ui.files

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileFormatsTest {
    @Test
    fun supportsCommonTextAndCodeFiles() {
        listOf("main.kt", "README.md", "config.json", "app.yaml", "index.html", "script.sh", "data.csv")
            .forEach { assertTrue(it, isEditableTextFile(it, 1024)) }
    }

    @Test
    fun supportsKnownExtensionlessFiles() {
        listOf("Makefile", "Dockerfile", "LICENSE", "README", "gradlew", ".gitignore", ".env.local")
            .forEach { assertTrue(it, isEditableTextFile(it, 1024)) }
    }

    @Test
    fun blocksBinaryAndUnknownFormats() {
        listOf("photo.png", "archive.zip", "document.pdf", "video.mp4", "app.apk", "unknown.bin")
            .forEach { assertFalse(it, isEditableTextFile(it, 1024)) }
    }

    @Test
    fun blocksOversizedFiles() {
        assertFalse(isEditableTextFile("large.log", MAX_EDITABLE_FILE_BYTES + 1))
        assertTrue(isEditableTextFile("small.log", MAX_EDITABLE_FILE_BYTES))
    }
}
