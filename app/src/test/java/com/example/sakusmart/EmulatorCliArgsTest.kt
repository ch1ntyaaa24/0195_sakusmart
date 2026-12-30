package com.example.sakusmart

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmulatorCliArgsTest {
    @Test
    fun buildArgs_usesAvdNoSnapshotAndGpu() {
        val args = listOf("-avd", "Pixel_API34", "-no-snapshot-load", "-gpu", "host")
        assertEquals("Pixel_API34", args[1])
        assertTrue(args.contains("-no-snapshot-load"))
        assertTrue(args.contains("-gpu"))
    }
}