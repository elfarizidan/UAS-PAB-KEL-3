package com.example.uas_kel3.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.data.repository.AuthRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Event
import com.example.uas_kel3.util.Resource

class SplashViewModel : BaseViewModel() {
    private val repo = AuthRepository()
    private val _me = MutableLiveData<Resource<User>>()
    val me: LiveData<Resource<User>> = _me

    /** Cek token tersimpan ke /me; sukses = token masih berlaku. */
    fun check() = _me.load {
        repo.me().also { if (it is Resource.Success) SessionManager.saveUser(it.data) }
    }
}

class LoginViewModel : BaseViewModel() {
    private val repo = AuthRepository()
    private val _loggedIn = MutableLiveData<Event<User>>()
    val loggedIn: LiveData<Event<User>> = _loggedIn

    fun login(username: String, password: String) = act({ repo.login(username, password) }) {
        SessionManager.save(it.token, it.user)
        _loggedIn.value = Event(it.user)
    }
}

class RegisterViewModel : BaseViewModel() {
    private val repo = AuthRepository()
    private val _registered = MutableLiveData<Event<String>>()
    val registered: LiveData<Event<String>> = _registered

    fun register(name: String, username: String, password: String) =
        act({ repo.register(name, username, password) }) { _registered.value = Event(it.username) }
}
