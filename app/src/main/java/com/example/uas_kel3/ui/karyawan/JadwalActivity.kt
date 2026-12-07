package com.example.uas_kel3.ui.karyawan

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.uas_kel3.data.remote.Jadwal
import com.example.uas_kel3.data.remote.Shift
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.data.repository.JadwalRepository
import com.example.uas_kel3.data.repository.ShiftRepository
import com.example.uas_kel3.data.repository.UserRepository
import com.example.uas_kel3.databinding.ActivityJadwalBinding
import com.example.uas_kel3.databinding.ItemJadwalBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.visible
import com.google.android.material.chip.Chip
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.time.LocalDate

class JadwalViewModel : BaseViewModel() {
    private val users = UserRepository()
    private val shifts = ShiftRepository()
    private val jadwal = JadwalRepository()

    /** Data pilihan: karyawan aktif + shift. */
    private val _options = MutableLiveData<Resource<Pair<List<User>, List<Shift>>>>()
    val options: LiveData<Resource<Pair<List<User>, List<Shift>>>> = _options
    private val _upcoming = MutableLiveData<List<Jadwal>?>()
    val upcoming: LiveData<List<Jadwal>?> = _upcoming

    var userId = 0
    var shiftId = 0
    val tanggal = sortedSetOf<String>()

    fun loadOptions() {
        _options.value = Resource.Loading
        viewModelScope.launch {
            val u = async { users.list(role = "karyawan", status = "aktif") }
            val s = async { shifts.list() }
            val ru = u.await()
            val rs = s.await()
            _options.value = when {
                ru is Resource.Error -> ru
                rs is Resource.Error -> rs
                else -> Resource.Success((ru as Resource.Success).data to (rs as Resource.Success).data)
            }
        }
    }

    fun loadUpcoming() {
        if (userId == 0) return
        viewModelScope.launch {
            (jadwal.list(userId = userId, dari = Format.today()) as? Resource.Success)?.let { _upcoming.value = it.data }
        }
    }

    fun save() = act({ jadwal.create(userId, shiftId, tanggal.toList()) }) {
        tanggal.clear()
        loadUpcoming()
    }

    fun delete(id: Int) = act({ jadwal.delete(id) }) { loadUpcoming() }
}

/** Atur jadwal: pilih karyawan, shift, dan banyak tanggal sekaligus. */
class JadwalActivity : BaseActivity<ActivityJadwalBinding>(ActivityJadwalBinding::inflate) {
    private val vm: JadwalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = binding
        setupToolbar(b.toolbar, "Atur Jadwal")
        val state = StateHelper(b.state, b.content)
        if (savedInstanceState == null) vm.userId = intent.getIntExtra("user_id", 0)

        b.calendar.minDate = System.currentTimeMillis() - 1000
        b.calendar.setOnDateChangeListener { _, year, month, day ->
            val date = LocalDate.of(year, month + 1, day).format(Format.iso)
            if (!vm.tanggal.add(date)) vm.tanggal.remove(date)
            renderTanggal()
        }

        vm.bindCommon(this, ::toast, onBusy = {
            b.progress.visible(it)
            b.btnSimpan.isEnabled = !it
        })
        vm.options.observe(this) { res ->
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.loadOptions() }
                is Resource.Success -> {
                    state.content()
                    val (users, shifts) = res.data
                    setupDropdowns(users, shifts)
                }
            }
        }
        vm.upcoming.observe(this) { renderUpcoming(it) }

        b.btnSimpan.setOnClickListener {
            b.tilKaryawan.error = if (vm.userId == 0) "Pilih karyawan" else null
            b.tilShift.error = if (vm.shiftId == 0) "Pilih shift" else null
            when {
                vm.userId == 0 || vm.shiftId == 0 -> Unit
                vm.tanggal.isEmpty() -> toast("Pilih minimal 1 tanggal di kalender")
                else -> vm.save()
            }
        }
        vm.message.observe(this) { renderTanggal() }

        if (vm.options.value == null) vm.loadOptions()
        renderTanggal()
        vm.loadUpcoming()
    }

    private fun setupDropdowns(users: List<User>, shifts: List<Shift>) {
        val b = binding
        b.acKaryawan.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, users.map { "${it.name} (@${it.username})" }))
        b.acShift.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, shifts.map { "${it.nama}  ${it.jam}  ${Format.rupiah(it.gaji)}" }))
        users.indexOfFirst { it.id == vm.userId }.takeIf { it >= 0 }?.let { b.acKaryawan.setText(b.acKaryawan.adapter.getItem(it).toString(), false) }
        shifts.indexOfFirst { it.id == vm.shiftId }.takeIf { it >= 0 }?.let { b.acShift.setText(b.acShift.adapter.getItem(it).toString(), false) }
        b.acKaryawan.setOnItemClickListener { _, _, pos, _ ->
            vm.userId = users[pos].id
            b.tilKaryawan.error = null
            vm.loadUpcoming()
        }
        b.acShift.setOnItemClickListener { _, _, pos, _ ->
            vm.shiftId = shifts[pos].id
            b.tilShift.error = null
        }
        if (users.isEmpty()) b.tilKaryawan.helperText = "Belum ada karyawan aktif"
        if (shifts.isEmpty()) b.tilShift.helperText = "Belum ada shift. Buat dulu di menu Shift."
    }

    private fun renderTanggal() {
        val b = binding
        b.chipTanggal.removeAllViews()
        vm.tanggal.forEach { date ->
            b.chipTanggal.addView(Chip(this).apply {
                text = Format.tanggalPendek(date)
                isCloseIconVisible = true
                setOnCloseIconClickListener { vm.tanggal.remove(date); renderTanggal() }
            })
        }
        b.tvDipilih.text = if (vm.tanggal.isEmpty()) "Belum ada tanggal dipilih." else "${vm.tanggal.size} tanggal dipilih:"
    }

    private fun renderUpcoming(list: List<Jadwal>?) {
        val b = binding
        b.jadwalList.removeAllViews()
        b.tvKosong.visible(list.isNullOrEmpty())
        b.tvKosong.text = if (vm.userId == 0) "Pilih karyawan untuk melihat jadwalnya." else "Belum ada jadwal mendatang."
        list.orEmpty().forEach { j ->
            val row = ItemJadwalBinding.inflate(layoutInflater, b.jadwalList, true)
            row.bindJadwal(j)
            row.btnDelete.visible(j.status != "hadir")
            row.btnDelete.setOnClickListener {
                confirm("Hapus jadwal?", "${Format.tanggal(j.tanggal)} · ${j.shift?.nama}", "Hapus") { vm.delete(j.id) }
            }
        }
    }
}
