package com.example.uas_kel3.ui.karyawan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.data.repository.IzinRepository
import com.example.uas_kel3.data.repository.JadwalRepository
import com.example.uas_kel3.data.repository.UserRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class KaryawanListViewModel : BaseViewModel() {
    private val users = UserRepository()
    private val izin = IzinRepository()

    private val _list = MutableLiveData<Resource<List<User>>>()
    val list: LiveData<Resource<List<User>>> = _list
    private val _pendaftar = MutableLiveData(0)
    val pendaftar: LiveData<Int> = _pendaftar
    private val _izin = MutableLiveData(0)
    val izinMenunggu: LiveData<Int> = _izin

    var status: String? = null
        private set
    private var query = ""
    private var searchJob: Job? = null

    fun load() {
        _list.load { users.list(role = "karyawan", status = status, q = query.ifBlank { null }) }
        viewModelScope.launch {
            (users.list(role = "karyawan", status = "menunggu") as? Resource.Success)?.let { _pendaftar.value = it.data.size }
            (izin.list("menunggu") as? Resource.Success)?.let { _izin.value = it.data.size }
        }
    }

    fun filter(status: String?) {
        this.status = status
        load()
    }

    fun search(q: String) {
        if (q == query) return
        query = q
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(400); load() }
    }
}

/** Persetujuan registrasi karyawan baru. */
class PersetujuanViewModel : BaseViewModel() {
    private val repo = UserRepository()
    private val _list = MutableLiveData<Resource<List<User>>>()
    val list: LiveData<Resource<List<User>>> = _list

    fun load() = _list.load { repo.list(role = "karyawan", status = "menunggu") }
    fun approve(id: Int) = act({ repo.approve(id) }) { load() }
    fun reject(id: Int) = act({ repo.reject(id) }) { load() }
}

/** Detail akun (karyawan atau owner) untuk owner. */
class UserDetailViewModel : BaseViewModel() {
    private val repo = UserRepository()
    private val jadwal = JadwalRepository()
    private val _user = MutableLiveData<Resource<User>>()
    val user: LiveData<Resource<User>> = _user
    var id = 0

    fun load() = _user.load { repo.detail(id) }
    fun setStatus(status: String) = act({ repo.setStatus(id, status) }) { load() }
    fun resetPassword(password: String) = act({ repo.resetPassword(id, password) })
    fun approve() = act({ repo.approve(id) }) { load() }
    fun reject() = act({ repo.reject(id) }, finish = true)
    fun deleteJadwal(jadwalId: Int) = act({ jadwal.delete(jadwalId) }) { load() }
}
