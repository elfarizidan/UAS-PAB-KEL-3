package com.example.uas_kel3.ui.common

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.uas_kel3.R
import com.example.uas_kel3.databinding.ActivityMainTabsBinding

/** Halaman utama dengan bottom navigation. Fragment tab disimpan (show/hide) agar state tidak hilang. */
abstract class MainTabsActivity : BaseActivity<ActivityMainTabsBinding>(ActivityMainTabsBinding::inflate) {
    abstract val menuRes: Int
    abstract fun createTab(itemId: Int): Fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.bottomNav.inflateMenu(menuRes)
        binding.bottomNav.setOnItemSelectedListener { showTab(it.itemId); true }
        binding.bottomNav.setOnItemReselectedListener { }
        if (savedInstanceState == null) showTab(binding.bottomNav.menu.getItem(0).itemId)
    }

    private fun showTab(itemId: Int) {
        val tag = "tab_$itemId"
        val fm = supportFragmentManager
        val tx = fm.beginTransaction()
        fm.fragments.forEach { if (it.tag != tag && !it.isHidden) tx.hide(it) }
        val existing = fm.findFragmentByTag(tag)
        if (existing == null) tx.add(R.id.container, createTab(itemId), tag) else tx.show(existing)
        tx.commit()
    }
}
