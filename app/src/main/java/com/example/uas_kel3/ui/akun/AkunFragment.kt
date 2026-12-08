package com.example.uas_kel3.ui.akun

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.databinding.FragmentAkunBinding
import com.example.uas_kel3.databinding.ItemUserBinding
import com.example.uas_kel3.ui.auth.openLogin
import com.example.uas_kel3.ui.common.BaseFragment
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.passwordDialog
import com.example.uas_kel3.ui.karyawan.UserDetailActivity
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.visible

/** Tab Akun (owner & karyawan): profil, ubah password, logout. Owner juga kelola akun owner + buat akun. */
class AkunFragment : BaseFragment<FragmentAkunBinding>(FragmentAkunBinding::inflate) {
    private val vm: AkunViewModel by viewModels()
    private var started = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        val state = StateHelper(b.state, b.content)
        b.ownerSection.visible(SessionManager.isOwner)
        b.swipe.setColorSchemeResources(R.color.primary)
        b.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(viewLifecycleOwner, { requireContext().toast(it) }, onBusy = { b.progress.visible(it) })
        vm.loggedOut.observe(viewLifecycleOwner) { it.getIfNotHandled()?.let { requireActivity().openLogin() } }
        vm.me.observe(viewLifecycleOwner) { res ->
            b.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (b.tvNama.text.isNullOrEmpty()) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    state.content()
                    val u = res.data
                    b.ivFoto.loadFoto(u.fotoUrl, circle = true)
                    b.tvNama.text = u.name
                    b.tvUsername.text = "@${u.username}"
                    b.tvRole.text = if (u.role == "owner") "Owner" else "Karyawan"
                }
            }
        }
        vm.owners.observe(viewLifecycleOwner) { renderOwners(it) }

        b.btnEdit.setOnClickListener { startActivity(Intent(requireContext(), EditProfilActivity::class.java)) }
        b.btnPassword.setOnClickListener {
            requireContext().passwordDialog("Ubah Password", askOld = true) { lama, baru -> vm.changePassword(lama, baru) }
        }
        b.btnLogout.setOnClickListener { requireContext().confirm("Keluar?", "Kamu harus login lagi untuk masuk.", "Keluar") { vm.logout() } }
        b.btnBuatAkun.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfilActivity::class.java).putExtra("create", true))
        }
    }

    private fun renderOwners(list: List<User>) {
        binding.ownerList.removeAllViews()
        list.forEach { u ->
            val row = ItemUserBinding.inflate(layoutInflater, binding.ownerList, true)
            row.ivFoto.loadFoto(u.fotoUrl, circle = true)
            row.tvNama.text = if (u.id == SessionManager.userId) "${u.name} (kamu)" else u.name
            row.tvSub.text = "@${u.username}"
            row.tvStatus.text = statusLabel(u.status)
            row.tvStatus.setTextColor(requireContext().statusColor(u.status))
            row.root.setOnClickListener {
                startActivity(Intent(requireContext(), UserDetailActivity::class.java).putExtra("id", u.id))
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
}
