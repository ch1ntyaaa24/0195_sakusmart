package com.example.sakusmart

import com.example.sakusmart.data.KebijakanKunci
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KebijakanKunciTest {
    private val mulai = 1_000_000L

    @Test
    fun belumPernahDitinggalkanTidakDikunci() {
        assertFalse(KebijakanKunci.perluKunci(0L, mulai))
    }

    @Test
    fun ditinggalkanSebentarTidakDikunci() {
        assertFalse(KebijakanKunci.perluKunci(mulai, mulai + 60_000L))
    }

    @Test
    fun tepatDiBatasTidakDikunci() {
        assertFalse(KebijakanKunci.perluKunci(mulai, mulai + KebijakanKunci.BATAS_MS))
    }

    @Test
    fun melebihiBatasDikunci() {
        assertTrue(KebijakanKunci.perluKunci(mulai, mulai + KebijakanKunci.BATAS_MS + 1))
    }

    @Test
    fun batasKustomDipakai() {
        assertTrue(KebijakanKunci.perluKunci(mulai, mulai + 11_000L, batasMs = 10_000L))
        assertFalse(KebijakanKunci.perluKunci(mulai, mulai + 9_000L, batasMs = 10_000L))
    }
}