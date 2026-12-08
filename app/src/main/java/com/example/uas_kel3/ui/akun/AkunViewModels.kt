package com.example.uas_kel3.ui.akun

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.data.repository.AuthRepository
import com.example.uas_kel3.data.repository.UserRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Event
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.launch
import java.io.File

class AkunViewModel : BaseViewModel() {
    private val auth = AuthRepository()
    private val users = UserRepository()

    private val _me = MutableLiveData<Resource<User>>()
    val me: LiveData<Resource<User>> = _me
    private val _owners = MutableLiveData<List<User>>()
    val owners: LiveData<List<User>> = _owners
    private val _loggedOut = MutableLiveData<Event<Unit>>()
    val loggedOut: LiveData<Event<Unit>> = _loggedOut

    fun load() {
        _me.load { auth.me().also { if (it is Resource.Success) SessionManager.saveUser(it.data) } }
        if (SessionManager.isOwner) {
            viewModelScope.launch { (users.list(role = "owner") as? Resource.Success)?.let { _owners.value = it.data } }
        }
    }

    fun changePassword(lama: String, baru: String) = act({ auth.updatePassword(lama, baru) })

    /** Hapus token di server lalu di HP. Jika server tidak terjangkau, tetap keluar di HP. */
    fun logout() = act({ auth.logout() }, onError = { finishLogout() }) { finishLogout() }

    private fun finishLogout() {
        SessionManager.clear()
        _loggedOut.value = Event(Unit)
    }
}

/**
 * Form profil:
 * - userId = 0 & create = false: ubah profil sendiri (PUT /me)
 * - userId > 0: owner mengubah akun lain (PUT /users/{id})
 * - create = true: owner membuat akun owner/karyawan (POST /users)
 */
class ProfilFormViewModel : BaseViewModel() {
    private val auth = AuthRepository()
    private val users = UserRepository()
    private val _user = MutableLiveData<Resource<User>>()
    val user: LiveData<Resource<User>> = _user
    var foto: File? = null
    var tanggalMasuk: String? = null

    fun load(userId: Int) = _user.load { if (userId == 0) auth.me() else users.detail(userId) }

    fun update(userId: Int, name: String, username: String) = act(
        {
            if (userId == 0) {
                auth.updateMe(name, username, foto).also { if (it is Resource.Success) SessionManager.saveUser(it.data) }
            } else {
                users.update(userId, name, username, tanggalMasuk, foto)
            }
        },
        finish = true,
    )

    fun create(role: String, name: String, username: String, password: String) =
        act({ users.create(role, name, username, password, tanggalMasuk, foto) }, finish = true)
}
