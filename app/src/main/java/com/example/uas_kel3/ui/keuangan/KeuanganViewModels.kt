package com.example.uas_kel3.ui.keuangan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.data.remote.Saldo
import com.example.uas_kel3.data.remote.Transaksi
import com.example.uas_kel3.data.repository.KeuanganRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class KeuanganViewModel : BaseViewModel() {
    private val repo = KeuanganRepository()
    private val _saldo = MutableLiveData<Saldo>()
    val saldo: LiveData<Saldo> = _saldo
    private val _list = MutableLiveData<Resource<List<Transaksi>>>()
    val list: LiveData<Resource<List<Transaksi>>> = _list

    var jenis: String? = null
    var dari: String? = null
    var sampai: String? = null
    private var query = ""
    private var searchJob: Job? = null

    fun load() {
        _list.load { repo.list(query.ifBlank { null }, jenis, dari, sampai) }
        viewModelScope.launch { (repo.saldo() as? Resource.Success)?.let { _saldo.value = it.data } }
    }

    fun search(q: String) {
        if (q == query) return
        query = q
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(400); load() }
    }

    fun setRange(dari: String?, sampai: String?) {
        this.dari = dari
        this.sampai = sampai
        load()
    }
}

class TransaksiFormViewModel : BaseViewModel() {
    private val repo = KeuanganRepository()

    fun save(id: Int, tanggal: String, jenis: String, deskripsi: String, nominal: Long) = act(
        { if (id == 0) repo.create(tanggal, jenis, deskripsi, nominal) else repo.update(id, tanggal, jenis, deskripsi, nominal) },
        finish = true,
    )

    fun delete(id: Int) = act({ repo.delete(id) }, finish = true)
}
