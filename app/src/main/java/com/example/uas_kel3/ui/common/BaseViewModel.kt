package com.example.uas_kel3.ui.common

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.util.Event
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.launch

/**
 * Dasar ViewModel:
 * - load(): isi LiveData<Resource> untuk data layar (loading/sukses/error).
 * - act(): aksi tombol (simpan, hapus) dengan status busy + pesan sekali tampil.
 */
open class BaseViewModel : ViewModel() {
    private val _busy = MutableLiveData(false)
    val busy: LiveData<Boolean> = _busy

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    /** Aksi selesai sukses (misal form tersimpan) -> layar biasanya ditutup. */
    private val _done = MutableLiveData<Event<Unit>>()
    val done: LiveData<Event<Unit>> = _done

    protected fun <T> MutableLiveData<Resource<T>>.load(block: suspend () -> Resource<T>) {
        value = Resource.Loading
        viewModelScope.launch { value = block() }
    }

    protected fun <T> act(
        block: suspend () -> Resource<T>,
        finish: Boolean = false,
        quiet: Boolean = false,
        onError: (String) -> Unit = {},
        onSuccess: (T) -> Unit = {},
    ) {
        if (_busy.value == true) return
        _busy.value = true
        viewModelScope.launch {
            when (val result = block()) {
                is Resource.Success -> {
                    if (!quiet && result.message.isNotBlank()) _message.value = Event(result.message)
                    onSuccess(result.data)
                    if (finish) _done.value = Event(Unit)
                }
                is Resource.Error -> {
                    if (!quiet) _message.value = Event(result.message)
                    onError(result.message)
                }
                Resource.Loading -> Unit
            }
            _busy.value = false
        }
    }

    protected fun say(text: String) {
        _message.value = Event(text)
    }
}

/** Sambungkan busy/message/done ke layar: progress tampil, tombol nonaktif, toast, tutup layar. */
fun BaseViewModel.bindCommon(
    owner: LifecycleOwner,
    showMessage: (String) -> Unit,
    onBusy: (Boolean) -> Unit = {},
    onDone: (() -> Unit)? = null,
) {
    busy.observe(owner) { onBusy(it) }
    message.observe(owner) { it.getIfNotHandled()?.let(showMessage) }
    if (onDone != null) done.observe(owner) { it.getIfNotHandled()?.let { onDone() } }
}
