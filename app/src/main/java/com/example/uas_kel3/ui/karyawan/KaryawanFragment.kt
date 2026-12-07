package com.example.uas_kel3.ui.karyawan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.databinding.FragmentListBinding
import com.example.uas_kel3.databinding.ItemUserBinding
import com.example.uas_kel3.databinding.ViewKaryawanActionsBinding
import com.example.uas_kel3.ui.common.BaseFragment
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.setupFilter
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible

/** Tab Karyawan: list + cari + filter status, dan pintasan QR, pendaftar, izin, jadwal, shift, payroll. */
class KaryawanFragment : BaseFragment<FragmentListBinding>(FragmentListBinding::inflate) {
    private val vm: KaryawanListViewModel by viewModels()
    private var started = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.title = "Karyawan"
        val actions = ViewKaryawanActionsBinding.inflate(layoutInflater, binding.header, true)
        binding.header.visible(true)
        binding.tilSearch.visible(true)
        binding.tilSearch.hint = "Cari nama atau username"
        binding.chipScroll.visible(true)
        binding.chips.setupFilter(
            listOf("Semua" to null, "Aktif" to "aktif", "Menunggu" to "menunggu", "Nonaktif" to "nonaktif"),
            vm.status,
        ) { vm.filter(it) }

        actions.btnQr.setOnClickListener { open(QrActivity::class.java) }
        actions.btnPersetujuan.setOnClickListener { open(PersetujuanActivity::class.java) }
        actions.btnIzin.setOnClickListener { open(IzinActivity::class.java) }
        actions.btnJadwal.setOnClickListener { open(JadwalActivity::class.java) }
        actions.btnShift.setOnClickListener { open(ShiftActivity::class.java) }
        actions.btnPayroll.setOnClickListener { open(PayrollActivity::class.java) }
        vm.pendaftar.observe(viewLifecycleOwner) { actions.btnPersetujuan.text = if (it > 0) "Pendaftar ($it)" else "Pendaftar" }
        vm.izinMenunggu.observe(viewLifecycleOwner) { actions.btnIzin.text = if (it > 0) "Izin/Sakit ($it)" else "Izin/Sakit" }

        val state = StateHelper(binding.state, binding.recycler)
        val adapter = SimpleAdapter<User, ItemUserBinding>(ItemUserBinding::inflate, { a, b -> a.id == b.id }) { u ->
            ivFoto.loadFoto(u.fotoUrl, circle = true)
            tvNama.text = u.name
            tvSub.text = "@${u.username}" + (u.tanggalMasuk?.let { "  ·  masuk ${Format.tanggalPendek(it)}" } ?: "")
            tvStatus.text = statusLabel(u.status)
            tvStatus.setTextColor(root.context.statusColor(u.status))
            tvBadge.visible(u.izinMenungguCount > 0)
            tvBadge.text = "${u.izinMenungguCount} pengajuan menunggu"
            root.setOnClickListener {
                startActivity(Intent(requireContext(), UserDetailActivity::class.java).putExtra("id", u.id))
            }
        }
        binding.recycler.adapter = adapter
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }
        binding.etSearch.doAfterTextChanged { vm.search(it?.toString()?.trim().orEmpty()) }

        vm.list.observe(viewLifecycleOwner) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (adapter.itemCount == 0) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, if (binding.etSearch.value.isEmpty()) "Belum ada karyawan" else "Karyawan tidak ditemukan")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isHidden) vm.load()
        started = true
    }

    override fun refresh() {
        if (started) vm.load()
    }

    private fun open(target: Class<*>) = startActivity(Intent(requireContext(), target))
}
