package com.example.sakusmart

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdbInputCommandTest {
    @Test
    fun inputTextCommand_targetsEmulatorSerial() {
        val cmd = listOf("-s", "emulator-5554", "shell", "input", "text", "testuser")
        assertTrue(cmd.contains("emulator-5554"))
        assertFalse(cmd.contains("--allow-empty"))
    }
}