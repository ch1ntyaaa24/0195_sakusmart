package com.example.sakusmart

import com.example.sakusmart.ui.WarnaKeluar
import com.example.sakusmart.ui.WarnaMasuk
import com.example.sakusmart.ui.hariIni
import com.example.sakusmart.ui.warnaStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KomponenUiTest {
    @Test
    fun statusMelampauiBerwarnaMerah() {
        assertEquals(WarnaKeluar, warnaStatus("MELAMPAUI"))
    }

    @Test
    fun statusAmanBerwarnaHijau() {
        assertEquals(WarnaMasuk, warnaStatus("AMAN"))
    }

    @Test
    fun statusTidakDikenalDianggapAman() {
        assertEquals(WarnaMasuk, warnaStatus("TIDAK_DIKENAL"))
    }

    @Test
    fun statusHampirHabisBerbedaDariLainnya() {
        val warna = warnaStatus("HAMPIR_HABIS")
        assertNotEquals(WarnaMasuk, warna)
        assertNotEquals(WarnaKeluar, warna)
    }

    @Test
    fun tanggalHariIniBerformatIso() {
        assertTrue(Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(hariIni()))
    }
}