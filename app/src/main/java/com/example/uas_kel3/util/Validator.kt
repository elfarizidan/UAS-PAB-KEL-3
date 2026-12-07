package com.example.uas_kel3.util

import com.google.android.material.textfield.TextInputLayout

/** Validasi form sederhana: tiap aturan memasang pesan error di TextInputLayout. */
class Validator {
    private var valid = true
    private val failed = mutableSetOf<TextInputLayout>()

    private fun check(layout: TextInputLayout, ok: Boolean, message: String): Validator {
        if (layout in failed) return this
        layout.error = if (ok) null else message
        if (!ok) {
            valid = false
            failed += layout
        }
        return this
    }

    private val TextInputLayout.text: String get() = editText?.value.orEmpty()

    fun required(layout: TextInputLayout, label: String) = check(layout, layout.text.isNotEmpty(), "$label wajib diisi")

    fun minLength(layout: TextInputLayout, label: String, min: Int) =
        check(layout, layout.text.length >= min, "$label minimal $min karakter")

    fun username(layout: TextInputLayout) = check(
        layout,
        layout.text.length >= 3 && Regex("^[A-Za-z0-9_-]+$").matches(layout.text),
        "Username minimal 3 karakter: huruf, angka, - atau _",
    )

    fun number(layout: TextInputLayout, label: String, min: Long = 0) = check(
        layout,
        layout.text.toLongOrNull()?.let { it >= min } == true,
        if (min > 0) "$label harus angka minimal $min" else "$label harus angka",
    )

    fun same(layout: TextInputLayout, other: TextInputLayout) =
        check(layout, layout.text == other.text, "Konfirmasi password tidak sama")

    fun rule(layout: TextInputLayout, ok: Boolean, message: String) = check(layout, ok, message)

    fun isValid(): Boolean = valid

    companion object {
        fun clear(vararg layouts: TextInputLayout) = layouts.forEach { it.error = null }
    }
}
