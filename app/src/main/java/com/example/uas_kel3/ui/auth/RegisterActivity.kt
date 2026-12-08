package com.example.uas_kel3.ui.auth

import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.databinding.ActivityRegisterBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class RegisterActivity : BaseActivity<ActivityRegisterBinding>(ActivityRegisterBinding::inflate) {
    override val requiresAuth = false
    private val vm: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupToolbar(binding.toolbar, "Daftar Karyawan")

        vm.bindCommon(this, ::toast, onBusy = {
            binding.progress.visible(it)
            binding.btnSubmit.isEnabled = !it
        })
        vm.registered.observe(this) { event ->
            event.getIfNotHandled()?.let {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Registrasi berhasil")
                    .setMessage("Akun @$it menunggu persetujuan owner. Kamu bisa login setelah disetujui.")
                    .setCancelable(false)
                    .setPositiveButton("OK") { _, _ -> finish() }
                    .show()
            }
        }

        binding.btnSubmit.setOnClickListener {
            val b = binding
            val ok = Validator()
                .required(b.tilName, "Nama")
                .username(b.tilUsername)
                .minLength(b.tilPassword, "Password", 8)
                .same(b.tilConfirm, b.tilPassword)
                .isValid()
            if (ok) vm.register(b.tilName.editText!!.value, b.tilUsername.editText!!.value, b.tilPassword.editText!!.value)
        }
    }
}
