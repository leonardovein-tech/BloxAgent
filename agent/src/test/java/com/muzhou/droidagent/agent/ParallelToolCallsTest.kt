package com.muzhou.droidagent.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParallelToolCallsTest {

    @Test
    fun parallelSubAgentsAreOffByDefault() {
        assertFalse(shouldRunParallelToolCalls(listOf("task", "task"), AgentSettings()))
    }

    @Test
    fun tasksRunInParallelWhenEnabled() {
        val settings = AgentSettings(parallelSubAgents = true, maxParallelSubAgents = 2)
        assertTrue(shouldRunParallelToolCalls(listOf("task", "task"), settings))
    }

    @Test
    fun singleTaskStaysSequential() {
        val settings = AgentSettings(parallelSubAgents = true)
        assertFalse(shouldRunParallelToolCalls(listOf("task"), settings))
    }

    @Test
    fun mixedToolCallsStaySequential() {
        val settings = AgentSettings(parallelSubAgents = true)
        assertFalse(shouldRunParallelToolCalls(listOf("task", "read_file"), settings))
    }

    @Test
    fun maxParallelDefaultsToThree() {
        assertTrue(AgentSettings().maxParallelSubAgents == 3)
    }
}
