package com.muzhou.droidagent.agent

import com.muzhou.droidagent.agent.mcp.McpToolProxy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class McpToolNameTest {

    @Test
    fun callNameUsesRemoteToolNameOnly() {
        assertEquals("mcp_mt_apk_read_text", McpToolProxy.buildToolName("mt_apk_read_text"))
    }

    @Test
    fun nonAsciiCharactersAreRemoved() {
        val name = McpToolProxy.buildToolName("MT工具_read")
        assertEquals("mcp_mt_read", name)
        assertTrue(name.all { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '-' })
    }

    @Test
    fun longNamesStayWithinLimit() {
        val name = McpToolProxy.buildToolName("a".repeat(200))
        assertTrue(name.length <= 64)
    }
}
