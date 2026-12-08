package com.example.uas_kel3.ui.common

import android.view.View
import com.example.uas_kel3.databinding.ViewStateBinding
import com.example.uas_kel3.util.visible

/** Mengatur tampilan loading / kosong / error untuk satu konten (list atau form). */
class StateHelper(private val state: ViewStateBinding, private val content: View? = null) {

    fun loading() {
        state.stateRoot.visible(true)
        state.stateProgress.visible(true)
        state.stateMessage.visible(false)
        state.stateRetry.visible(false)
        content?.visible(false)
    }

    fun empty(message: String) {
        state.stateRoot.visible(true)
        state.stateProgress.visible(false)
        state.stateMessage.visible(true)
        state.stateMessage.text = message
        state.stateRetry.visible(false)
        content?.visible(false)
    }

    fun error(message: String, retry: () -> Unit) {
        state.stateRoot.visible(true)
        state.stateProgress.visible(false)
        state.stateMessage.visible(true)
        state.stateMessage.text = message
        state.stateRetry.visible(true)
        state.stateRetry.setOnClickListener { retry() }
        content?.visible(false)
    }

    fun content() {
        state.stateRoot.visible(false)
        content?.visible(true)
    }

    /** Pola umum list: data kosong = pesan kosong, ada isi = tampilkan konten. */
    fun <T> list(items: List<T>, emptyMessage: String) {
        if (items.isEmpty()) empty(emptyMessage) else content()
    }
}
