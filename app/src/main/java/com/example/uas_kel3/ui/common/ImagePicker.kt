package com.example.uas_kel3.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream

/**
 * Pilih foto dari galeri (photo picker) atau kamera, lalu kompres ke JPEG maks 1280px
 * supaya di bawah batas upload backend (2 MB). Harus dibuat saat Activity dibuat.
 */
class ImagePicker(private val activity: ComponentActivity, private val onPicked: (File) -> Unit) {
    private var cameraUri: Uri? = null

    private val gallery = activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { handle(it) }
    }

    private val camera = activity.registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) cameraUri?.let { handle(it) }
    }

    fun show() {
        MaterialAlertDialogBuilder(activity)
            .setTitle("Pilih Foto")
            .setItems(arrayOf("Galeri", "Kamera")) { _, which -> if (which == 0) openGallery() else openCamera() }
            .show()
    }

    private fun openGallery() = gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    private fun openCamera() {
        val file = File(imageDir(activity), "kamera_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
        cameraUri = uri
        camera.launch(uri)
    }

    private fun handle(uri: Uri) {
        runCatching { compress(activity, uri) }.getOrNull()?.let(onPicked)
    }

    companion object {
        private const val MAX_SIZE = 1280

        private fun imageDir(context: Context) = File(context.cacheDir, "images").apply { mkdirs() }

        fun compress(context: Context, uri: Uri): File {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val scale = minOf(1f, MAX_SIZE.toFloat() / maxOf(w, h))
                decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
            }
            val out = File(imageDir(context), "upload_${System.currentTimeMillis()}.jpg")
            FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            return out
        }

        fun preview(file: File): Bitmap? = BitmapFactory.decodeFile(file.absolutePath)
    }
}
