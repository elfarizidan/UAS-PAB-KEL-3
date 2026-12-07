package com.example.uas_kel3.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.util.Event

/** Dipicu saat server membalas 401: token tidak berlaku lagi, user harus login ulang. */
object SessionEvents {
    private val _expired = MutableLiveData<Event<Unit>>()
    val expired: LiveData<Event<Unit>> = _expired

    fun notifyExpired() = _expired.postValue(Event(Unit))
}
