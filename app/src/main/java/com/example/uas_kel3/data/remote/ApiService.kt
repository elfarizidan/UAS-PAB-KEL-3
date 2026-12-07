package com.example.uas_kel3.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

typealias Res<T> = Response<ApiResponse<T>>
typealias Fields = Map<String, @JvmSuppressWildcards Any?>
typealias Parts = Map<String, @JvmSuppressWildcards RequestBody>

/** Endpoint backend Laravel (prefix /api). Update dengan foto = POST multipart + _method=PUT. */
interface ApiService {
    // Auth
    @POST("register") suspend fun register(@Body body: Fields): Res<User>
    @POST("login") suspend fun login(@Body body: Fields): Res<LoginData>
    @POST("logout") suspend fun logout(): Res<Any?>

    // Profil
    @GET("me") suspend fun me(): Res<User>
    @Multipart @POST("me") suspend fun updateMe(@PartMap parts: Parts, @Part foto: MultipartBody.Part?): Res<User>
    @PUT("me/password") suspend fun updatePassword(@Body body: Fields): Res<Any?>

    // User (owner)
    @GET("users") suspend fun users(
        @Query("role") role: String? = null,
        @Query("status") status: String? = null,
        @Query("q") q: String? = null,
    ): Res<List<User>>
    @Multipart @POST("users") suspend fun createUser(@PartMap parts: Parts, @Part foto: MultipartBody.Part?): Res<User>
    @GET("users/{id}") suspend fun user(@Path("id") id: Int): Res<User>
    @Multipart @POST("users/{id}") suspend fun updateUser(@Path("id") id: Int, @PartMap parts: Parts, @Part foto: MultipartBody.Part?): Res<User>
    @PUT("users/{id}/password") suspend fun resetPassword(@Path("id") id: Int, @Body body: Fields): Res<Any?>
    @PATCH("users/{id}/approve") suspend fun approveUser(@Path("id") id: Int): Res<User>
    @DELETE("users/{id}/reject") suspend fun rejectUser(@Path("id") id: Int): Res<Any?>
    @PATCH("users/{id}/status") suspend fun updateUserStatus(@Path("id") id: Int, @Body body: Fields): Res<User>

    // Menu
    @GET("menus") suspend fun menus(@Query("q") q: String? = null): Res<List<Menu>>
    @Multipart @POST("menus") suspend fun createMenu(@PartMap parts: Parts, @Part foto: MultipartBody.Part?): Res<Menu>
    @GET("menus/{id}") suspend fun menu(@Path("id") id: Int): Res<Menu>
    @Multipart @POST("menus/{id}") suspend fun updateMenu(@Path("id") id: Int, @PartMap parts: Parts, @Part foto: MultipartBody.Part?): Res<Menu>
    @PATCH("menus/{id}/stok") suspend fun updateStok(@Path("id") id: Int, @Body body: Fields): Res<Menu>
    @DELETE("menus/{id}") suspend fun deleteMenu(@Path("id") id: Int): Res<Any?>

    // Penjualan
    @GET("penjualan/hari-ini") suspend fun penjualanHariIni(): Res<Penjualan>
    @PUT("penjualan/hari-ini") suspend fun simpanPenjualan(@Body body: PenjualanBody): Res<Penjualan>
    @POST("penjualan/hari-ini/tutup") suspend fun tutupToko(): Res<Penjualan>
    @GET("penjualan") suspend fun riwayatPenjualan(@Query("dari") dari: String? = null, @Query("sampai") sampai: String? = null): Res<List<Penjualan>>
    @GET("penjualan/{id}") suspend fun penjualan(@Path("id") id: Int): Res<Penjualan>

    // Shift
    @GET("shifts") suspend fun shifts(): Res<List<Shift>>
    @POST("shifts") suspend fun createShift(@Body body: Fields): Res<Shift>
    @PUT("shifts/{id}") suspend fun updateShift(@Path("id") id: Int, @Body body: Fields): Res<Shift>
    @DELETE("shifts/{id}") suspend fun deleteShift(@Path("id") id: Int): Res<Any?>

    // Jadwal
    @GET("jadwal") suspend fun jadwal(
        @Query("user_id") userId: Int? = null,
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null,
    ): Res<List<Jadwal>>
    @POST("jadwal") suspend fun createJadwal(@Body body: JadwalBody): Res<JadwalDibuat>
    @DELETE("jadwal/{id}") suspend fun deleteJadwal(@Path("id") id: Int): Res<Any?>
    @GET("me/jadwal") suspend fun myJadwal(): Res<List<Jadwal>>

    // QR + absen
    @GET("qr") suspend fun qr(): Res<QrData>
    @POST("qr/refresh") suspend fun refreshQr(): Res<QrData>
    @POST("absen/checkin") suspend fun checkin(@Body body: Fields): Res<Jadwal>

    // Izin/sakit
    @POST("izin") suspend fun ajukanIzin(@Body body: Fields): Res<Pengajuan>
    @GET("me/izin") suspend fun myIzin(): Res<List<Pengajuan>>
    @GET("izin") suspend fun izin(@Query("status") status: String? = null): Res<List<Pengajuan>>
    @PATCH("izin/{id}/approve") suspend fun approveIzin(@Path("id") id: Int): Res<Pengajuan>
    @PATCH("izin/{id}/reject") suspend fun rejectIzin(@Path("id") id: Int): Res<Pengajuan>

    // Gaji
    @GET("gaji") suspend fun gaji(@Query("status") status: String? = null, @Query("user_id") userId: Int? = null): Res<List<Gaji>>
    @PATCH("gaji/{id}/bonus") suspend fun bonusGaji(@Path("id") id: Int, @Body body: Fields): Res<Gaji>
    @PATCH("gaji/{id}/bayar") suspend fun bayarGaji(@Path("id") id: Int): Res<Gaji>
    @GET("me/gaji") suspend fun myGaji(): Res<List<Gaji>>

    // Keuangan
    @GET("saldo") suspend fun saldo(): Res<Saldo>
    @GET("transaksi") suspend fun transaksi(
        @Query("q") q: String? = null,
        @Query("jenis") jenis: String? = null,
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null,
    ): Res<List<Transaksi>>
    @POST("transaksi") suspend fun createTransaksi(@Body body: Fields): Res<Transaksi>
    @PUT("transaksi/{id}") suspend fun updateTransaksi(@Path("id") id: Int, @Body body: Fields): Res<Transaksi>
    @DELETE("transaksi/{id}") suspend fun deleteTransaksi(@Path("id") id: Int): Res<Any?>
}
