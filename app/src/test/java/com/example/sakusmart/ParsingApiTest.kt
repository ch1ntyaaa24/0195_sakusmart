package com.example.sakusmart

import com.example.sakusmart.data.Anggaran
import com.example.sakusmart.data.ApiResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsingApiTest {
    private val gson = Gson()

    @Test
    fun parseDaftarAnggaran() {
        val json = """{"success":true,"data":[{"id_anggaran":1,"id_kategori":2,"nama_kategori":"Makanan","bulan":12,"tahun":2026,"batas_nominal":100000,"terpakai":85000,"sisa":15000,"persentase":85,"status":"HAMPIR_HABIS"}]}"""
        val type = object : TypeToken<ApiResponse<List<Anggaran>>>() {}.type
        val res: ApiResponse<List<Anggaran>> = gson.fromJson(json, type)
        assertTrue(res.success)
        assertEquals(1, res.data?.size)
        val a = res.data!![0]
        assertEquals("HAMPIR_HABIS", a.status)
        assertEquals(85.0, a.persentase, 0.0)
        assertEquals(15000.0, a.sisa, 0.0)
    }

    @Test
    fun parsePeringatanAnggaranDariTransaksi() {
        val json = """{"success":true,"message":"Transaksi disimpan","data":{"id_transaksi":5},"peringatan_anggaran":{"status":"MELAMPAUI","persentase":115,"pesan":"Pengeluaran melampaui 100% batas anggaran"}}"""
        val type = object : TypeToken<ApiResponse<Any>>() {}.type
        val res: ApiResponse<Any> = gson.fromJson(json, type)
        assertEquals("MELAMPAUI", res.peringatan_anggaran?.status)
        assertEquals(115.0, res.peringatan_anggaran?.persentase ?: 0.0, 0.0)
    }

    @Test
    fun parseResponsGagalTanpaData() {
        val json = """{"success":false,"message":"Username sudah digunakan"}"""
        val type = object : TypeToken<ApiResponse<Any>>() {}.type
        val res: ApiResponse<Any> = gson.fromJson(json, type)
        assertFalse(res.success)
        assertNull(res.data)
        assertEquals("Username sudah digunakan", res.message)
    }
}