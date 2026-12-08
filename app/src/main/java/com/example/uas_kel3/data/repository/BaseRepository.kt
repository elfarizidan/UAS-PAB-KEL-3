package com.example.uas_kel3.data.repository

import com.example.uas_kel3.data.remote.ApiClient
import com.example.uas_kel3.data.remote.ApiResponse
import com.example.uas_kel3.data.remote.ApiService
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.io.IOException

abstract class BaseRepository {
    protected val api: ApiService get() = ApiClient.api

    /** Membungkus panggilan API jadi Resource: Success berisi data, Error berisi pesan dari server. */
    protected suspend fun <T> call(block: suspend ApiService.() -> Response<ApiResponse<T>>): Resource<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.block()
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    @Suppress("UNCHECKED_CAST")
                    Resource.Success(body.data as T, body.message.orEmpty())
                } else {
                    Resource.Error(errorMessage(response))
                }
            } catch (e: IOException) {
                Resource.Error("Tidak bisa terhubung ke server. Cek koneksi internet dan alamat server.")
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Terjadi kesalahan")
            }
        }

    private fun errorMessage(response: Response<*>): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()
        val parsed = raw?.let { runCatching { ApiClient.gson.fromJson(it, ApiResponse::class.java) }.getOrNull() }
        return parsed?.message?.takeIf { it.isNotBlank() } ?: when (response.code()) {
            401 -> "Sesi berakhir, silakan login lagi"
            403 -> "Kamu tidak punya akses"
            404 -> "Data tidak ditemukan"
            else -> "Server error (${response.code()})"
        }
    }

    protected fun text(value: String): RequestBody = value.toRequestBody("text/plain".toMediaType())

    protected fun Map<String, String?>.toParts(): Map<String, RequestBody> =
        filterValues { it != null }.mapValues { text(it.value!!) }

    protected fun File?.toFotoPart(): MultipartBody.Part? = this?.let {
        MultipartBody.Part.createFormData("foto", it.name, it.asRequestBody("image/jpeg".toMediaType()))
    }
}
