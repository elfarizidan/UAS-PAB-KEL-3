package com.example.uas_kel3.ui.penjualan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Penjualan
import com.example.uas_kel3.data.remote.PenjualanDetail
import com.example.uas_kel3.data.remote.PenjualanItem
import com.example.uas_kel3.databinding.FragmentPenjualanBinding
import com.example.uas_kel3.databinding.ItemPenjualanRowBinding
import com.example.uas_kel3.ui.common.BaseFragment
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.color
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible

/** Tab Penjualan: isi jumlah terjual per menu, sisa = dibawa - terjual, lalu Tutup Toko. */
class PenjualanFragment : BaseFragment<FragmentPenjualanBinding>(FragmentPenjualanBinding::inflate) {
    private val vm: PenjualanViewModel by viewModels()
    private lateinit var state: StateHelper
    private var rows: List<Pair<PenjualanDetail, ItemPenjualanRowBinding>> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        state = StateHelper(binding.state, binding.content)
        binding.toolbar.inflateMenu(R.menu.menu_penjualan)
        binding.toolbar.setOnMenuItemClickListener {
            startActivity(Intent(requireContext(), RiwayatPenjualanActivity::class.java)); true
        }
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(viewLifecycleOwner, { requireContext().toast(it) }, onBusy = {
            binding.btnSimpan.isEnabled = !it
            binding.btnTutup.isEnabled = !it
        })
        vm.penjualan.observe(viewLifecycleOwner) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (rows.isEmpty()) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> render(res.data)
            }
        }

        binding.btnSimpan.setOnClickListener { collect()?.let { vm.simpan(it) } }
        binding.btnTutup.setOnClickListener {
            val items = collect() ?: return@setOnClickListener
            requireContext().confirm(
                "Tutup Toko?",
                "Penjualan hari ini akan dikunci, total masuk ke saldo, dan stok semua menu kembali ke 0.",
                "Tutup Toko",
            ) { vm.tutup(items) }
        }

        if (savedInstanceState == null || vm.penjualan.value == null) vm.load()
    }

    override fun refresh() {
        if (view != null) vm.load()
    }

    private fun render(p: Penjualan) {
        state.content()
        binding.tvTanggal.text = Format.tanggal(p.tanggal)
        binding.tvStatus.text = statusLabel(p.status)
        binding.tvStatus.setTextColor(requireContext().color(if (p.isTutup) R.color.error else R.color.success))

        val detail = p.detail.orEmpty().filter { p.isTutup || it.qtyBawa > 0 || it.qtyTerjual > 0 }
        binding.tvInfo.text = when {
            p.isTutup -> "Toko sudah ditutup ${Format.jam(p.ditutupPada)}. Penjualan terkunci."
            detail.isEmpty() -> "Belum ada stok. Isi stok tiap menu di tab Menu dulu."
            else -> "Isi jumlah porsi terjual. Terjual tidak boleh lebih dari dibawa."
        }
        binding.actions.visible(!p.isTutup)

        binding.rows.removeAllViews()
        rows = detail.map { d ->
            val row = ItemPenjualanRowBinding.inflate(layoutInflater, binding.rows, true)
            row.tvNama.text = d.menu?.nama ?: "Menu #${d.menuId}"
            row.tvHarga.text = Format.rupiah(d.harga)
            row.etTerjual.setText(d.qtyTerjual.toString())
            row.etTerjual.isEnabled = !p.isTutup
            row.etTerjual.doAfterTextChanged { updateRow(d, row); updateTotal() }
            updateRow(d, row)
            d to row
        }
        updateTotal()
    }

    private fun terjual(row: ItemPenjualanRowBinding) = row.etTerjual.value.toIntOrNull() ?: 0

    private fun updateRow(d: PenjualanDetail, row: ItemPenjualanRowBinding) {
        val qty = terjual(row)
        row.tvStok.text = "Dibawa ${d.qtyBawa}  ·  Sisa ${d.qtyBawa - qty}"
        row.tvSubtotal.text = Format.rupiah(d.harga * qty)
        row.tilTerjual.error = if (qty > d.qtyBawa) "Maks ${d.qtyBawa}" else null
    }

    private fun updateTotal() {
        binding.tvTotal.text = Format.rupiah(rows.sumOf { (d, row) -> d.harga * terjual(row) })
    }

    /** Ambil input terjual; null jika ada yang melebihi jumlah dibawa. */
    private fun collect(): List<PenjualanItem>? {
        val invalid = rows.filter { (d, row) -> terjual(row) > d.qtyBawa }
        if (invalid.isNotEmpty()) {
            requireContext().toast("Terjual ${invalid.first().first.menu?.nama} melebihi jumlah dibawa")
            invalid.first().second.etTerjual.requestFocus()
            return null
        }
        return rows.map { (d, row) -> PenjualanItem(d.menuId, terjual(row)) }
    }
}
