package com.example.sakusmart

import com.example.sakusmart.ui.rupiah
import org.junit.Assert.assertEquals
import org.junit.Test

class RupiahTest {
    @Test
    fun formatDenganPemisahRibuan() {
        assertEquals("Rp 1.250.000", rupiah(1250000.0))
    }

    @Test
    fun formatNol() {
        assertEquals("Rp 0", rupiah(0.0))
    }

    @Test
    fun formatSeribu() {
        assertEquals("Rp 1.000", rupiah(1000.0))
    }
}