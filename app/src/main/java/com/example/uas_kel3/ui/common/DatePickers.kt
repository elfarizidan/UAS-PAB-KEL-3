package com.example.uas_kel3.ui.common

import androidx.fragment.app.FragmentManager
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toLocalDate() = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Pilih satu tanggal, hasil "yyyy-MM-dd". */
fun FragmentManager.pickDate(title: String, initial: String?, onPicked: (String) -> Unit) {
    val start = runCatching { LocalDate.parse(initial) }.getOrDefault(LocalDate.now())
    val picker = MaterialDatePicker.Builder.datePicker().setTitleText(title).setSelection(start.toUtcMillis()).build()
    picker.addOnPositiveButtonClickListener { onPicked(it.toLocalDate().toString()) }
    picker.show(this, "date")
}

/** Pilih rentang tanggal, hasil pasangan "yyyy-MM-dd". */
fun FragmentManager.pickRange(title: String, onPicked: (String, String) -> Unit) {
    val picker = MaterialDatePicker.Builder.dateRangePicker().setTitleText(title).build()
    picker.addOnPositiveButtonClickListener { onPicked(it.first.toLocalDate().toString(), it.second.toLocalDate().toString()) }
    picker.show(this, "range")
}
