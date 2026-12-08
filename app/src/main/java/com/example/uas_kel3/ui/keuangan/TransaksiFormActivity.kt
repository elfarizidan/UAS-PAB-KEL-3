package com.example.uas_kel3.ui.keuangan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Transaksi
import com.example.uas_kel3.databinding.ActivityTransaksiFormBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.pickDate
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible

/** Catat / ubah / hapus transaksi manual (pemasukan atau pengeluaran). */
class TransaksiFormActivity : BaseActivity<ActivityTransaksiFormBinding>(ActivityTransaksiFormBinding::inflate) {
    private val vm: TransaksiFormViewModel by viewModels()
    private var tanggal = Format.today()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = binding
        val id = intent.getIntExtra("id", 0)
        setupToolbar(b.toolbar, if (id == 0) "Catat Transaksi" else "Ubah Transaksi")

        tanggal = savedInstanceState?.getString("tanggal") ?: intent.getStringExtra("tanggal") ?: Format.today()
        if (savedInstanceState == null) {
            b.toggleJenis.check(if (intent.getStringExtra("jenis") == "pemasukan") R.id.btnPemasukan else R.id.btnPengeluaran)
            b.tilDeskripsi.editText?.setText(intent.getStringExtra("deskripsi").orEmpty())
            intent.getLongExtra("nominal", 0).takeIf { it > 0 }?.let { b.tilNominal.editText?.setText(it.toString()) }
        }
        b.tilTanggal.editText?.setText(Format.tanggal(tanggal))
        b.tilTanggal.editText?.setOnClickListener {
            supportFragmentManager.pickDate("Tanggal transaksi", tanggal) {
                tanggal = it
                b.tilTanggal.editText?.setText(Format.tanggal(it))
            }
        }

        if (id != 0) {
            b.toolbar.inflateMenu(R.menu.menu_delete)
            b.toolbar.setOnMenuItemClickListener {
                confirm("Hapus transaksi?", "Saldo akan dihitung ulang.", "Hapus") { vm.delete(id) }
                true
            }
        }

        vm.bindCommon(this, ::toast, onBusy = {
            b.progress.visible(it)
            b.btnSave.isEnabled = !it
        }, onDone = { finish() })

        b.btnSave.setOnClickListener {
            val ok = Validator()
                .required(b.tilDeskripsi, "Deskripsi")
                .number(b.tilNominal, "Nominal", min = 1)
                .isValid()
            if (ok) {
                val jenis = if (b.toggleJenis.checkedButtonId == R.id.btnPemasukan) "pemasukan" else "pengeluaran"
                vm.save(id, tanggal, jenis, b.tilDeskripsi.editText!!.value, b.tilNominal.editText!!.value.toLong())
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tanggal", tanggal)
    }

    companion object {
        fun intent(context: Context, t: Transaksi) = Intent(context, TransaksiFormActivity::class.java)
            .putExtra("id", t.id)
            .putExtra("tanggal", t.tanggal)
            .putExtra("jenis", t.jenis)
            .putExtra("deskripsi", t.deskripsi)
            .putExtra("nominal", t.nominal)
    }
}
