package com.example.uas_kel3.ui.common

import android.content.Context
import android.view.LayoutInflater
import com.example.uas_kel3.databinding.DialogPasswordBinding
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Dialog password dengan validasi (min 8, konfirmasi sama). Dialog tetap terbuka bila input salah.
 * askOld = true untuk ubah password sendiri (cek password lama).
 */
fun Context.passwordDialog(title: String, askOld: Boolean, onSubmit: (old: String, new: String) -> Unit) {
    val b = DialogPasswordBinding.inflate(LayoutInflater.from(this))
    b.tilLama.visible(askOld)
    val dialog = MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setView(b.root)
        .setNegativeButton("Batal", null)
        .setPositiveButton("Simpan", null)
        .show()
    dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
        val v = Validator()
        if (askOld) v.required(b.tilLama, "Password lama")
        val ok = v.minLength(b.tilBaru, "Password", 8).same(b.tilKonfirmasi, b.tilBaru).isValid()
        if (ok) {
            onSubmit(b.tilLama.editText!!.value, b.tilBaru.editText!!.value)
            dialog.dismiss()
        }
    }
}
