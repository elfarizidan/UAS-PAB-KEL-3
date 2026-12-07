package com.example.uas_kel3.ui.akun

import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.databinding.ActivityProfilFormBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.ImagePicker
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.pickDate
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import coil.load
import coil.transform.CircleCropTransformation

/**
 * Ubah profil sendiri, ubah akun lain (extra "user_id"), atau buat akun baru (extra "create").
 * Semua mendukung upload foto profil.
 */
class EditProfilActivity : BaseActivity<ActivityProfilFormBinding>(ActivityProfilFormBinding::inflate) {
    private val vm: ProfilFormViewModel by viewModels()
    private val picker = ImagePicker(this) { file ->
        vm.foto = file
        showLocalFoto()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = binding
        val userId = intent.getIntExtra("user_id", 0)
        val create = intent.getBooleanExtra("create", false)
        setupToolbar(b.toolbar, if (create) "Buat Akun" else if (userId == 0) "Ubah Profil" else "Ubah Akun")
        val state = StateHelper(b.state, b.content)

        b.toggleRole.visible(create)
        b.passwordSection.visible(create)
        b.tilTanggal.visible(create || userId != 0)
        if (savedInstanceState == null && create) {
            b.toggleRole.check(R.id.btnRoleKaryawan)
            vm.tanggalMasuk = Format.today()
        }
        b.btnSave.text = if (create) "Buat Akun" else "Simpan Perubahan"
        renderTanggal()
        b.tilTanggal.editText?.setOnClickListener {
            supportFragmentManager.pickDate("Tanggal masuk", vm.tanggalMasuk) {
                vm.tanggalMasuk = it
                renderTanggal()
            }
        }

        vm.bindCommon(this, ::toast, onBusy = {
            b.progress.visible(it)
            b.btnSave.isEnabled = !it
        }, onDone = { finish() })

        if (create) {
            b.ivFoto.loadFoto(null, circle = true)
        } else {
            vm.user.observe(this) { res ->
                when (res) {
                    Resource.Loading -> state.loading()
                    is Resource.Error -> state.error(res.message) { vm.load(userId) }
                    is Resource.Success -> {
                        state.content()
                        val u = res.data
                        if (savedInstanceState == null) {
                            b.tilName.editText?.setText(u.name)
                            b.tilUsername.editText?.setText(u.username)
                            if (vm.tanggalMasuk == null) vm.tanggalMasuk = u.tanggalMasuk
                            renderTanggal()
                        }
                        if (vm.foto == null) b.ivFoto.loadFoto(u.fotoUrl, circle = true)
                    }
                }
            }
            if (vm.user.value == null) vm.load(userId)
        }
        if (vm.foto != null) showLocalFoto()

        b.btnFoto.setOnClickListener { picker.show() }
        b.btnSave.setOnClickListener {
            val v = Validator().required(b.tilName, "Nama").username(b.tilUsername)
            if (create) v.minLength(b.tilPassword, "Password", 8).same(b.tilConfirm, b.tilPassword)
            if (!v.isValid()) return@setOnClickListener
            val name = b.tilName.editText!!.value
            val username = b.tilUsername.editText!!.value
            if (create) {
                val role = if (b.toggleRole.checkedButtonId == R.id.btnRoleOwner) "owner" else "karyawan"
                vm.create(role, name, username, b.tilPassword.editText!!.value)
            } else {
                vm.update(userId, name, username)
            }
        }
    }

    private fun renderTanggal() {
        binding.tilTanggal.editText?.setText(vm.tanggalMasuk?.let { Format.tanggal(it) }.orEmpty())
    }

    private fun showLocalFoto() {
        binding.ivFoto.load(vm.foto) { transformations(CircleCropTransformation()) }
    }
}
