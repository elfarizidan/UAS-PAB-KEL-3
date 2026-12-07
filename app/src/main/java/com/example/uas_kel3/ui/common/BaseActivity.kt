package com.example.uas_kel3.ui.common

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import com.example.uas_kel3.R
import com.example.uas_kel3.data.SessionEvents
import com.example.uas_kel3.ui.auth.LoginActivity
import com.example.uas_kel3.util.toast
import com.google.android.material.appbar.MaterialToolbar

abstract class BaseActivity<VB : ViewBinding>(private val inflate: (LayoutInflater) -> VB) : AppCompatActivity() {
    protected lateinit var binding: VB

    /** Layar yang butuh login akan kembali ke Login saat token ditolak server. */
    protected open val requiresAuth = true

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime(),
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        if (requiresAuth) {
            SessionEvents.expired.observe(this) { event ->
                event.getIfNotHandled()?.let {
                    toast("Sesi berakhir, silakan login lagi")
                    startActivity(
                        Intent(this, LoginActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                    )
                }
            }
        }
    }

    protected fun setupToolbar(toolbar: MaterialToolbar, title: String, back: Boolean = true) {
        toolbar.title = title
        if (back) {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
            toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
    }
}
