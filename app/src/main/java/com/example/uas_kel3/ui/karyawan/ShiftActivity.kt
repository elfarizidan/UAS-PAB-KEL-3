package com.example.uas_kel3.ui.karyawan

import android.content.DialogInterface
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Shift
import com.example.uas_kel3.data.repository.ShiftRepository
import com.example.uas_kel3.databinding.ActivityListBinding
import com.example.uas_kel3.databinding.DialogShiftBinding
import com.example.uas_kel3.databinding.ItemSimpleBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class ShiftViewModel : BaseViewModel() {
    private val repo = ShiftRepository()
    private val _list = MutableLiveData<Resource<List<Shift>>>()
    val list: LiveData<Resource<List<Shift>>> = _list

    fun load() = _list.load { repo.list() }

    fun save(id: Int, nama: String, mulai: String, selesai: String, gaji: Long) =
        act({ if (id == 0) repo.create(nama, mulai, selesai, gaji) else repo.update(id, nama, mulai, selesai, gaji) }) { load() }

    fun delete(id: Int) = act({ repo.delete(id) }) { load() }
}

/** CRUD shift: nama, jam mulai-selesai, gaji per shift. */
class ShiftActivity : BaseActivity<ActivityListBinding>(ActivityListBinding::inflate) {
    private val vm: ShiftViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Kelola Shift")
        val state = StateHelper(binding.state, binding.recycler)
        binding.fab.visible(true)
        binding.fab.setOnClickListener { form(null) }

        val adapter = SimpleAdapter<Shift, ItemSimpleBinding>(ItemSimpleBinding::inflate, { a, b -> a.id == b.id }) { s ->
            tvTitle.text = s.nama
            tvSub.text = s.jam
            tvValue.text = Format.rupiah(s.gaji)
            btnDelete.visible(true)
            btnDelete.setOnClickListener {
                confirm("Hapus ${s.nama}?", "Jadwal mendatang yang belum hadir di shift ini ikut dihapus. Gaji yang sudah tercatat tidak berubah.", "Hapus") {
                    vm.delete(s.id)
                }
            }
            root.setOnClickListener { form(s) }
        }
        binding.recycler.adapter = adapter
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(this, ::toast)
        vm.list.observe(this) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (adapter.itemCount == 0) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, "Belum ada shift. Tekan + untuk menambah.")
                }
            }
        }
        if (vm.list.value == null) vm.load()
    }

    private fun form(shift: Shift?) {
        val d = DialogShiftBinding.inflate(layoutInflater)
        shift?.let {
            d.tilNama.editText?.setText(it.nama)
            d.tilMulai.editText?.setText(it.jamMulai)
            d.tilSelesai.editText?.setText(it.jamSelesai)
            d.tilGaji.editText?.setText(it.gaji.toString())
        }
        d.tilMulai.editText?.setOnClickListener { pickTime(d.tilMulai) }
        d.tilSelesai.editText?.setOnClickListener { pickTime(d.tilSelesai) }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (shift == null) "Tambah Shift" else "Ubah Shift")
            .setView(d.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val mulai = d.tilMulai.editText!!.value
            val selesai = d.tilSelesai.editText!!.value
            val ok = Validator()
                .required(d.tilNama, "Nama shift")
                .required(d.tilMulai, "Jam mulai")
                .required(d.tilSelesai, "Jam selesai")
                .rule(d.tilSelesai, selesai > mulai, "Harus setelah jam mulai")
                .number(d.tilGaji, "Gaji")
                .isValid()
            if (ok) {
                vm.save(shift?.id ?: 0, d.tilNama.editText!!.value, mulai, selesai, d.tilGaji.editText!!.value.toLong())
                dialog.dismiss()
            }
        }
    }

    private fun pickTime(til: TextInputLayout) {
        val current = til.editText!!.value.split(":").mapNotNull { it.toIntOrNull() }
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(current.getOrElse(0) { 6 })
            .setMinute(current.getOrElse(1) { 0 })
            .setTitleText(til.hint)
            .build()
        picker.addOnPositiveButtonClickListener {
            til.editText!!.setText(String.format("%02d:%02d", picker.hour, picker.minute))
        }
        picker.show(supportFragmentManager, "time")
    }
}
