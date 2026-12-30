package com.example.sakusmart.data

/**
 * Aturan kunci otomatis (SRS 5.3 Manajemen Sesi): aplikasi meminta PIN lagi
 * jika ditinggalkan lebih lama dari batas waktu.
 */
object KebijakanKunci {
    const val BATAS_MS = 2 * 60 * 1000L

    fun perluKunci(waktuBerhenti: Long, sekarang: Long, batasMs: Long = BATAS_MS): Boolean =
        waktuBerhenti > 0 && sekarang - waktuBerhenti > batasMs
}