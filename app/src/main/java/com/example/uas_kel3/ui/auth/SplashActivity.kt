package com.example.uas_kel3.ui.auth

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.databinding.ActivitySplashBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.util.Resource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity<ActivitySplashBinding>(ActivitySplashBinding::inflate) {
    override val requiresAuth = false
    private val vm: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val state = StateHelper(binding.state)

        vm.me.observe(this) { res ->
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Success -> openHome()
                is Resource.Error ->
                    if (!SessionManager.isLoggedIn) openLogin() // token ditolak (401)
                    else state.error(res.message) { vm.check() }
            }
        }

        if (savedInstanceState == null) {
            lifecycleScope.launch {
                delay(600)
                if (SessionManager.isLoggedIn) vm.check() else openLogin()
            }
        }
    }
}
