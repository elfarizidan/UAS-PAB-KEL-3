package com.example.uas_kel3.ui.penjualan

import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.databinding.ActivityDetailPenjualanBinding
import com.example.uas_kel3.databinding.ItemDetailRowBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.statusLabel

class DetailPenjualanActivity : BaseActivity<ActivityDetailPenjualanBinding>(ActivityDetailPenjualanBinding::inflate) {
    private val vm: DetailPenjualanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Detail Penjualan")
        val id = intent.getIntExtra("id", 0)
        val state = StateHelper(binding.state, binding.content)

        vm.detail.observe(this) { res ->
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load(id) }
                is Resource.Success -> {
                    state.content()
                    val p = res.data
                    binding.tvTanggal.text = Format.tanggal(p.tanggal)
                    binding.tvInfo.text = if (p.isTutup) {
                        "Ditutup ${Format.jam(p.ditutupPada)}${p.penutup?.let { " oleh ${it.name}" } ?: ""}"
                    } else {
                        statusLabel(p.status)
                    }
                    binding.tvTotal.text = Format.rupiah(p.total)
                    binding.rows.removeAllViews()
                    p.detail.orEmpty().forEach { d ->
                        val row = ItemDetailRowBinding.inflate(layoutInflater, binding.rows, true)
                        row.tvTitle.text = d.menu?.nama ?: "Menu #${d.menuId}"
                        row.tvSub.text = "${Format.rupiah(d.harga)} · dibawa ${d.qtyBawa}, terjual ${d.qtyTerjual}, sisa ${d.sisa}"
                        row.tvValue.text = Format.rupiah(d.subtotal)
                    }
                }
            }
        }
        if (vm.detail.value == null) vm.load(id)
    }
}
