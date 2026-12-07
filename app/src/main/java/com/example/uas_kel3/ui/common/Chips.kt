package com.example.uas_kel3.ui.common

import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

/** Isi ChipGroup filter. options: label ke nilai (null = semua). */
fun ChipGroup.setupFilter(options: List<Pair<String, String?>>, selected: String?, onChange: (String?) -> Unit) {
    removeAllViews()
    options.forEachIndexed { i, (label, value) ->
        val chip = Chip(context).apply {
            id = 1000 + i
            text = label
            isCheckable = true
            isChecked = value == selected
            tag = value
        }
        addView(chip)
    }
    setOnCheckedStateChangeListener { group, ids ->
        ids.firstOrNull()?.let { onChange(group.findViewById<Chip>(it).tag as String?) }
    }
}
