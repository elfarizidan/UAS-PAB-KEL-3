package com.example.uas_kel3.ui.karyawan

import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.databinding.ActivityListBinding
import com.example.uas_kel3.databinding.ItemUserBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.SimpleAdapter
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.visible

/** Setujui / tolak akun karyawan yang baru mendaftar. */
class PersetujuanActivity : BaseActivity<ActivityListBinding>(ActivityListBinding::inflate) {
    private val vm: PersetujuanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Persetujuan Registrasi")
        val state = StateHelper(binding.state, binding.recycler)

        val adapter = SimpleAdapter<User, ItemUserBinding>(ItemUserBinding::inflate, { a, b -> a.id == b.id }) { u ->
            ivFoto.loadFoto(u.fotoUrl, circle = true)
            tvNama.text = u.name
            tvSub.text = "@${u.username}  ·  daftar ${Format.tanggalPendek(u.createdAt)}"
            tvStatus.text = ""
            actions.visible(true)
            btnSetujui.setOnClickListener {
                confirm("Setujui ${u.name}?", "Akun jadi aktif dan bisa login.", "Setujui") { vm.approve(u.id) }
            }
            btnTolak.setOnClickListener {
                confirm("Tolak ${u.name}?", "Akun pendaftar akan dihapus.", "Tolak") { vm.reject(u.id) }
            }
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
                    state.list(res.data, "Tidak ada pendaftar baru")
                }
            }
        }
        if (vm.list.value == null) vm.load()
    }
}
