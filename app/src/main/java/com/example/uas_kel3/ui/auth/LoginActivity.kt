package com.example.uas_kel3.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.databinding.ActivityLoginBinding
import com.example.uas_kel3.databinding.DialogInputBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LoginActivity : BaseActivity<ActivityLoginBinding>(ActivityLoginBinding::inflate) {
    override val requiresAuth = false
    private val vm: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vm.bindCommon(this, ::toast, onBusy = {
            binding.progress.visible(it)
            binding.btnLogin.isEnabled = !it
        })
        vm.loggedIn.observe(this) { it.getIfNotHandled()?.let { openHome() } }

        binding.btnLogin.setOnClickListener { submit() }
        binding.etPassword.setOnEditorActionListener { _, action, _ ->
            (action == EditorInfo.IME_ACTION_DONE).also { if (it) submit() }
        }
        binding.btnRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
        binding.btnServer.setOnClickListener { editServer() }
    }

    private fun submit() {
        val ok = Validator()
            .required(binding.tilUsername, "Username")
            .required(binding.tilPassword, "Password")
            .isValid()
        if (ok) vm.login(binding.etUsername.value, binding.etPassword.value)
    }

    /** Ganti alamat API, misal untuk HP asli: http://192.168.1.10:8000/api/ */
    private fun editServer() {
        val dialog = DialogInputBinding.inflate(layoutInflater)
        dialog.til.hint = "Alamat API"
        dialog.et.inputType = InputType.TYPE_TEXT_VARIATION_URI
        dialog.et.setText(SessionManager.baseUrl)
        MaterialAlertDialogBuilder(this)
            .setTitle("Atur server")
            .setMessage("Emulator: http://10.0.2.2:8000/api/")
            .setView(dialog.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                var url = dialog.et.value
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    if (!url.endsWith("/")) url += "/"
                    SessionManager.baseUrl = url
                    toast("Server disimpan")
                } else {
                    toast("Alamat harus diawali http:// atau https://")
                }
            }
            .show()
    }
}
