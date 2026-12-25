package com.example.sakusmart.data

import okhttp3.ResponseBody
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/register") suspend fun register(@Body b: RegisterRequest): ApiResponse<AuthData>
    @POST("api/auth/login") suspend fun login(@Body b: LoginRequest): ApiResponse<AuthData>
    @PUT("api/auth/pin") suspend fun setPin(@Body b: PinRequest): ApiResponse<Any>
    @POST("api/auth/verify-pin") suspend fun verifyPin(@Body b: PinRequest): ApiResponse<Any>

    @GET("api/kategori") suspend fun kategori(@Query("jenis") jenis: String?): ApiResponse<List<Kategori>>
    @POST("api/kategori") suspend fun tambahKategori(@Body b: KategoriRequest): ApiResponse<Kategori>
    @PUT("api/kategori/{id}") suspend fun ubahKategori(@Path("id") id: Int, @Body b: NamaRequest): ApiResponse<Any>
    @DELETE("api/kategori/{id}") suspend fun hapusKategori(@Path("id") id: Int): ApiResponse<Any>

    @GET("api/transaksi")
    suspend fun transaksi(
        @Query("q") q: String?, @Query("jenis") jenis: String?,
        @Query("id_kategori") idKategori: Int?, @Query("dari") dari: String?,
        @Query("sampai") sampai: String?, @Query("limit") limit: Int = 100
    ): ApiResponse<List<Transaksi>>

    @POST("api/transaksi") suspend fun tambahTransaksi(@Body b: TransaksiRequest): ApiResponse<Any>
    @PUT("api/transaksi/{id}") suspend fun ubahTransaksi(@Path("id") id: Int, @Body b: TransaksiRequest): ApiResponse<Any>
    @DELETE("api/transaksi/{id}") suspend fun hapusTransaksi(@Path("id") id: Int): ApiResponse<Any>

    @GET("api/anggaran") suspend fun anggaran(@Query("bulan") bulan: Int, @Query("tahun") tahun: Int): ApiResponse<List<Anggaran>>
    @PUT("api/anggaran") suspend fun simpanAnggaran(@Body b: AnggaranRequest): ApiResponse<Any>
    @DELETE("api/anggaran/{id}") suspend fun hapusAnggaran(@Path("id") id: Int): ApiResponse<Any>

    @GET("api/dashboard/ringkasan") suspend fun ringkasan(@Query("bulan") bulan: Int, @Query("tahun") tahun: Int): ApiResponse<Ringkasan>
    @GET("api/dashboard/per-kategori") suspend fun perKategori(@Query("bulan") bulan: Int, @Query("tahun") tahun: Int): ApiResponse<PerKategori>
    @GET("api/dashboard/tren") suspend fun tren(@Query("tahun") tahun: Int): ApiResponse<Tren>

    @GET("api/export/transaksi") suspend fun export(): ResponseBody
}