package com.example.uas_kel3.ui.owner

import com.example.uas_kel3.R
import com.example.uas_kel3.ui.akun.AkunFragment
import com.example.uas_kel3.ui.common.MainTabsActivity
import com.example.uas_kel3.ui.karyawan.KaryawanFragment
import com.example.uas_kel3.ui.keuangan.KeuanganFragment
import com.example.uas_kel3.ui.menu.MenuFragment
import com.example.uas_kel3.ui.penjualan.PenjualanFragment

/** Owner: 5 tab — Penjualan, Menu, Karyawan, Keuangan, Akun. */
class OwnerMainActivity : MainTabsActivity() {
    override val menuRes = R.menu.nav_owner

    override fun createTab(itemId: Int) = when (itemId) {
        R.id.tab_menu -> MenuFragment()
        R.id.tab_karyawan -> KaryawanFragment()
        R.id.tab_keuangan -> KeuanganFragment()
        R.id.tab_akun -> AkunFragment()
        else -> PenjualanFragment()
    }
}
