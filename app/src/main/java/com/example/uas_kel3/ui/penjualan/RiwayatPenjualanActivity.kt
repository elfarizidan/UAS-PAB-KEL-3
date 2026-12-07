package com.example.uas_kel3.ui.penjualan

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Penjualan
import com.example.uas_kel3.databinding.ActivityListBinding
import com.example.uas_kel3.databinding.ItemRiwayatPenjualanBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.statusLabel

class RiwayatPenjualanActivity : BaseActivity<ActivityListBinding>(ActivityListBinding::inflate) {
    private val vm: RiwayatPenjualanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Riwayat Penjualan")
        val state = StateHelper(binding.state, binding.recycler)

        val adapter = SimpleAdapter<Penjualan, ItemRiwayatPenjualanBinding>(
            ItemRiwayatPenjualanBinding::inflate, { a, b -> a.id == b.id },
        ) { p ->
            tvTanggal.text = Format.tanggal(p.tanggal)
            tvInfo.text = "${statusLabel(p.status)}  ·  ${p.totalTerjual ?: 0} porsi terjual"
            tvTotal.text = Format.rupiah(p.total)
            root.setOnClickListener {
                startActivity(Intent(this@RiwayatPenjualanActivity, DetailPenjualanActivity::class.java).putExtra("id", p.id))
            }
        }
        binding.recycler.adapter = adapter
        binding.swipe.setColorSchemeResources(R.color.primary)
        binding.swipe.setOnRefreshListener { vm.load() }

        vm.list.observe(this) { res ->
            binding.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    adapter.submitList(res.data)
                    state.list(res.data, "Belum ada riwayat penjualan")
                }
            }
        }
        if (vm.list.value == null) vm.load()
    }
}
