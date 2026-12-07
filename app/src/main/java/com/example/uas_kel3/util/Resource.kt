package com.example.uas_kel3.util

/** Status data untuk UI: loading, sukses, atau gagal dengan pesan. */
sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T, val message: String = "") : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/** Event sekali pakai (toast, navigasi) agar tidak terulang saat rotasi layar. */
class Event<out T>(private val content: T) {
    private var handled = false

    fun getIfNotHandled(): T? = if (handled) null else content.also { handled = true }
}
