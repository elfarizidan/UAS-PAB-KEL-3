package com.example.uas_kel3.ui.penjualan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.data.remote.Penjualan
import com.example.uas_kel3.data.remote.PenjualanItem
import com.example.uas_kel3.data.repository.PenjualanRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Resource

class PenjualanViewModel : BaseViewModel() {
    private val repo = PenjualanRepository()
    private val _penjualan = MutableLiveData<Resource<Penjualan>>()
    val penjualan: LiveData<Resource<Penjualan>> = _penjualan

    fun load() = _penjualan.load { repo.hariIni() }

    fun simpan(items: List<PenjualanItem>) = act({ repo.simpan(items) }) { _penjualan.value = Resource.Success(it) }

    /** Simpan jumlah terjual terakhir, lalu tutup toko (kunci penjualan, catat pemasukan, stok jadi 0). */
    fun tutup(items: List<PenjualanItem>) = act({
        val saved = if (items.isEmpty()) null else repo.simpan(items)
        if (saved is Resource.Error) saved else repo.tutup()
    }) { _penjualan.value = Resource.Success(it) }
}

class RiwayatPenjualanViewModel : BaseViewModel() {
    private val repo = PenjualanRepository()
    private val _list = MutableLiveData<Resource<List<Penjualan>>>()
    val list: LiveData<Resource<List<Penjualan>>> = _list

    fun load() = _list.load { repo.riwayat() }
}

class DetailPenjualanViewModel : BaseViewModel() {
    private val repo = PenjualanRepository()
    private val _detail = MutableLiveData<Resource<Penjualan>>()
    val detail: LiveData<Resource<Penjualan>> = _detail

    fun load(id: Int) = _detail.load { repo.detail(id) }
}
