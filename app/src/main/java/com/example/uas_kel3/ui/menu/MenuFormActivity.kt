package com.example.uas_kel3.ui.menu

import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.databinding.ActivityMenuFormBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.ImagePicker
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible

/** Tambah / ubah menu, termasuk upload foto dari galeri atau kamera. */
class MenuFormActivity : BaseActivity<ActivityMenuFormBinding>(ActivityMenuFormBinding::inflate) {
    private val vm: MenuFormViewModel by viewModels()
    private val picker = ImagePicker(this) { file ->
        vm.foto = file
        binding.ivFoto.setImageBitmap(ImagePicker.preview(file))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra("id", 0)
        val b = binding
        setupToolbar(b.toolbar, if (id == 0) "Tambah Menu" else "Ubah Menu")
        val state = StateHelper(b.state, b.content)

        if (id != 0) {
            b.toolbar.inflateMenu(R.menu.menu_delete)
            b.toolbar.setOnMenuItemClickListener {
                confirm("Hapus menu?", "Menu yang pernah terjual hanya disembunyikan agar riwayat penjualan tetap utuh.", "Hapus") {
                    vm.delete(id)
                }
                true
            }
        }

        vm.bindCommon(this, ::toast, onBusy = {
            b.progress.visible(it)
            b.btnSave.isEnabled = !it
        }, onDone = { finish() })

        vm.menu.observe(this) { res ->
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load(id) }
                is Resource.Success -> {
                    state.content()
                    val m = res.data
                    if (savedInstanceState == null) {
                        b.tilNama.editText?.setText(m.nama)
                        b.tilDeskripsi.editText?.setText(m.deskripsi.orEmpty())
                        b.tilHarga.editText?.setText(m.harga.toString())
                        b.tilStok.editText?.setText(m.stok.toString())
                    }
                    if (vm.foto == null) b.ivFoto.loadFoto(m.fotoUrl)
                }
            }
        }
        if (id != 0 && vm.menu.value == null) vm.load(id)
        vm.foto?.let { b.ivFoto.setImageBitmap(ImagePicker.preview(it)) }

        b.btnFoto.setOnClickListener { picker.show() }
        b.btnSave.setOnClickListener {
            if (b.tilStok.editText!!.value.isEmpty()) b.tilStok.editText!!.setText("0")
            val ok = Validator()
                .required(b.tilNama, "Nama menu")
                .number(b.tilHarga, "Harga")
                .number(b.tilStok, "Stok")
                .isValid()
            if (ok) {
                vm.save(
                    id,
                    b.tilNama.editText!!.value,
                    b.tilDeskripsi.editText!!.value,
                    b.tilHarga.editText!!.value.toLong(),
                    b.tilStok.editText!!.value.toInt(),
                )
            }
        }
    }
}
