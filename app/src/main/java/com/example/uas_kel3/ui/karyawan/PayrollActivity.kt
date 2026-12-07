package com.example.uas_kel3.ui.karyawan

import android.content.DialogInterface
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Gaji
import com.example.uas_kel3.data.repository.GajiRepository
import com.example.uas_kel3.databinding.ActivityListBinding
import com.example.uas_kel3.databinding.DialogBonusBinding
import com.example.uas_kel3.databinding.ItemIzinBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.setupFilter
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PayrollViewModel : BaseViewModel() {
    private val repo = GajiRepository()
    private val _list = MutableLiveData<Resource<List<Gaji>>>()
    val list: LiveData<Resource<List<Gaji>>> = _list
    var status: String? = "belum"

    fun load() = _list.load { repo.list(status) }
    fun bonus(id: Int, bonus: Long, ket: String) = act({ repo.bonus(id, bonus, ket) }) { load() }
    fun bayar(id: Int) = act({ repo.bayar(id) }) { load() }
}

/** Rincian gaji pokok per shift yang dihadiri (dipakai Payroll dan Gaji Saya). */
fun Gaji.rincian(): String {
    val shifts = jadwal.orEmpty().filter { it.status == "hadir" }
        .joinToString(", ") { "${it.shift?.nama ?: "Shift"} ${Format.rupiah(it.gajiShift ?: 0)}" }
    val bonusText = if (bonus > 0) "\nBonus ${Format.rupiah(bonus)}${keteranganBonus?.let { " ($it)" } ?: ""}" else ""
    return "Gaji pokok ${Format.rupiah(gajiPokok)}" + (if (shifts.isNotEmpty()) " — $shifts" else "") + bonusText +
        "\nTotal ${Format.rupiah(total)}"
}

/** Payroll harian: filter status, isi bonus, tandai dibayar (otomatis jadi pengeluaran). */
class PayrollActivity : BaseActivity<ActivityListBinding>(ActivityListBinding::inflate) {
    private val vm: PayrollViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Payroll")
        val state = StateHelper(binding.state, binding.recycler)
        binding.chipScroll.visible(true)
        binding.chips.setupFilter(
            listOf("Belum dibayar" to "belum", "Sudah dibayar" to "sudah", "Semua" to null),
            vm.status,
        ) { vm.status = it; vm.load() }

        val adapter = SimpleAdapter<Gaji, ItemIzinBinding>(ItemIzinBinding::inflate, { a, b -> a.id == b.id }) { g ->
            tvTitle.text = g.user?.name ?: "-"
            tvSub.text = Format.tanggal(g.tanggal)
            tvBody.text = g.rincian()
            tvStatus.text = statusLabel(g.status)
            tvStatus.setTextColor(root.context.statusColor(g.status))
            tvExtra.visible(g.isDibayar)
            tvExtra.text = "Dibayar ${Format.tanggalPendek(g.dibayarPada)} ${Format.jam(g.dibayarPada)}"
            actions.visible(!g.isDibayar)
            btnNegative.text = "Bonus"
            btnPositive.text = "Tandai Dibayar"
            btnNegative.setOnClickListener { bonusDialog(g) }
            btnPositive.setOnClickListener {
                confirm(
                    "Tandai dibayar?",
                    "${g.user?.name}: ${Format.rupiah(g.total)} dicatat sebagai pengeluaran. Gaji lalu terkunci.",
                    "Bayar",
                ) { vm.bayar(g.id) }
            }
        }
        binding.recycler.adapter = adapter
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(this, ::toast)
        vm.list.observe(this) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, "Belum ada data gaji. Gaji tercatat otomatis saat karyawan check-in.")
                }
            }
        }
        if (vm.list.value == null) vm.load()
    }

    private fun bonusDialog(g: Gaji) {
        val d = DialogBonusBinding.inflate(layoutInflater)
        d.tilBonus.editText?.setText(g.bonus.toString())
        d.tilKeterangan.editText?.setText(g.keteranganBonus.orEmpty())
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Bonus ${g.user?.name}")
            .setView(d.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            if (Validator().number(d.tilBonus, "Bonus").isValid()) {
                vm.bonus(g.id, d.tilBonus.editText!!.value.toLong(), d.tilKeterangan.editText!!.value)
                dialog.dismiss()
            }
        }
    }
}
