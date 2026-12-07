package com.example.uas_kel3.ui.auth

import android.app.Activity
import android.content.Intent
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.ui.karyawan.KaryawanMainActivity
import com.example.uas_kel3.ui.owner.OwnerMainActivity

/** Arahkan ke halaman utama sesuai role, dan bersihkan back stack. */
fun Activity.openHome() {
    val target = if (SessionManager.isOwner) OwnerMainActivity::class.java else KaryawanMainActivity::class.java
    startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

fun Activity.openLogin() {
    startActivity(
        Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
    )
}
