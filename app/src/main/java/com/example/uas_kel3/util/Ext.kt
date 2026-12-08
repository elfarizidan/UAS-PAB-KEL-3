package com.example.uas_kel3.util

import android.content.Context
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import coil.load
import coil.transform.CircleCropTransformation
import com.example.uas_kel3.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Context.toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

fun View.visible(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

val EditText.value: String get() = text?.toString()?.trim().orEmpty()

fun Context.confirm(title: String, message: String, positive: String = "Ya", onYes: () -> Unit) {
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setNegativeButton("Batal", null)
        .setPositiveButton(positive) { _, _ -> onYes() }
        .show()
}

fun Context.info(title: String, message: String) {
    MaterialAlertDialogBuilder(this).setTitle(title).setMessage(message).setPositiveButton("OK", null).show()
}

fun ImageView.loadFoto(url: String?, circle: Boolean = false) {
    load(url) {
        crossfade(false)
        placeholder(if (circle) R.drawable.ic_person else R.drawable.ic_image)
        error(if (circle) R.drawable.ic_person else R.drawable.ic_image)
        if (circle) transformations(CircleCropTransformation())
    }
}

fun Context.color(id: Int) = ContextCompat.getColor(this, id)

/** Warna teks status (jadwal, gaji, akun): hanya teks berwarna, tanpa badge warna-warni. */
fun Context.statusColor(status: String): Int = color(
    when (status) {
        "hadir", "aktif", "disetujui", "sudah", "pemasukan" -> R.color.success
        "alpa", "nonaktif", "ditolak", "pengeluaran" -> R.color.error
        "menunggu", "izin", "sakit", "belum" -> R.color.secondary
        else -> R.color.on_surface_variant
    },
)

fun statusLabel(status: String): String = when (status) {
    "terjadwal" -> "Terjadwal"
    "hadir" -> "Hadir"
    "izin" -> "Izin"
    "sakit" -> "Sakit"
    "alpa" -> "Alpa"
    "menunggu" -> "Menunggu"
    "disetujui" -> "Disetujui"
    "ditolak" -> "Ditolak"
    "aktif" -> "Aktif"
    "nonaktif" -> "Nonaktif"
    "sudah" -> "Sudah dibayar"
    "belum" -> "Belum dibayar"
    "buka" -> "Buka"
    "tutup" -> "Tutup"
    else -> Format.capitalize(status)
}
