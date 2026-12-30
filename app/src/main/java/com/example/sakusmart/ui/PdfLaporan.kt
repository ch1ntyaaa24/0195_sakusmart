package com.example.sakusmart.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.sakusmart.data.Transaksi
import java.io.File
import java.io.IOException

/** Membuat laporan transaksi dalam format PDF (SRS REQ-19) dan mengembalikan lokasi berkas. */
fun buatPdfLaporan(context: Context, data: List<Transaksi>): String {
    val lebar = 595
    val tinggi = 842
    val doc = PdfDocument()
    val teks = Paint().apply { textSize = 10f }
    val tebal = Paint().apply { textSize = 10f; isFakeBoldText = true }
    val judul = Paint().apply { textSize = 16f; isFakeBoldText = true }

    var nomor = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(lebar, tinggi, nomor).create())
    var canvas = page.canvas
    var y = 56f

    fun kepala() {
        canvas.drawText("Tanggal", 40f, y, tebal)
        canvas.drawText("Jenis", 120f, y, tebal)
        canvas.drawText("Kategori", 200f, y, tebal)
        canvas.drawText("Catatan", 300f, y, tebal)
        canvas.drawText("Nominal", 470f, y, tebal)
        y += 16f
    }

    fun halamanBaru() {
        doc.finishPage(page)
        nomor++
        page = doc.startPage(PdfDocument.PageInfo.Builder(lebar, tinggi, nomor).create())
        canvas = page.canvas
        y = 56f
        kepala()
    }

    canvas.drawText("Laporan Transaksi SakuSmart", 40f, y, judul)
    y += 20f
    canvas.drawText("Dibuat: ${hariIni()}", 40f, y, teks)
    y += 28f
    kepala()

    var masuk = 0.0
    var keluar = 0.0
    for (t in data) {
        if (y > tinggi - 80f) halamanBaru()
        if (t.jenis == "Pemasukan") masuk += t.nominal else keluar += t.nominal
        canvas.drawText(t.tanggal, 40f, y, teks)
        canvas.drawText(t.jenis, 120f, y, teks)
        canvas.drawText(t.nama_kategori.take(16), 200f, y, teks)
        canvas.drawText((t.catatan ?: "-").take(24), 300f, y, teks)
        canvas.drawText(rupiah(t.nominal), 470f, y, teks)
        y += 15f
    }

    if (y > tinggi - 100f) halamanBaru()
    y += 14f
    canvas.drawText("Total pemasukan : ${rupiah(masuk)}", 40f, y, tebal)
    y += 15f
    canvas.drawText("Total pengeluaran : ${rupiah(keluar)}", 40f, y, tebal)
    y += 15f
    canvas.drawText("Saldo : ${rupiah(masuk - keluar)}", 40f, y, tebal)
    doc.finishPage(page)

    val nama = "laporan-sakusmart-${System.currentTimeMillis()}.pdf"
    val lokasi: String
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, nama)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Gagal membuat file")
        context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
        lokasi = "folder Download/$nama"
    } else {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val file = File(dir, nama)
        file.outputStream().use { doc.writeTo(it) }
        lokasi = file.absolutePath
    }
    doc.close()
    return lokasi
}