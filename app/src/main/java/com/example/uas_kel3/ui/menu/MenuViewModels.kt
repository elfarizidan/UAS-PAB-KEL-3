package com.example.uas_kel3.ui.menu

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.data.remote.Menu
import com.example.uas_kel3.data.repository.MenuRepository
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class MenuListViewModel : BaseViewModel() {
    private val repo = MenuRepository()
    private val _menus = MutableLiveData<Resource<List<Menu>>>()
    val menus: LiveData<Resource<List<Menu>>> = _menus
    private var query = ""
    private var searchJob: Job? = null

    fun load() = _menus.load { repo.list(query.ifBlank { null }) }

    /** Cari nama menu, ditunda 400 ms agar tidak memanggil API tiap ketikan. */
    fun search(q: String) {
        if (q == query) return
        query = q
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            load()
        }
    }

    fun updateStok(id: Int, stok: Int) = act({ repo.updateStok(id, stok) }) { load() }
}

class MenuFormViewModel : BaseViewModel() {
    private val repo = MenuRepository()
    private val _menu = MutableLiveData<Resource<Menu>>()
    val menu: LiveData<Resource<Menu>> = _menu
    var foto: File? = null

    fun load(id: Int) = _menu.load { repo.detail(id) }

    fun save(id: Int, nama: String, deskripsi: String, harga: Long, stok: Int) = act(
        { if (id == 0) repo.create(nama, deskripsi, harga, stok, foto) else repo.update(id, nama, deskripsi, harga, stok, foto) },
        finish = true,
    )

    fun delete(id: Int) = act({ repo.delete(id) }, finish = true)
}
