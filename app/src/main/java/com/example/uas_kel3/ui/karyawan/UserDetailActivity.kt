package com.example.uas_kel3.ui.karyawan

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.example.uas_kel3.R
import com.example.uas_kel3.data.SessionManager
import com.example.uas_kel3.data.remote.User
import com.example.uas_kel3.databinding.ActivityUserDetailBinding
import com.example.uas_kel3.databinding.ItemJadwalBinding
import com.example.uas_kel3.ui.akun.EditProfilActivity
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.ui.common.passwordDialog
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.loadFoto
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.visible

/** Detail akun untuk owner: profil, tanggal masuk, aktif/nonaktif, reset password, jadwal. */
class UserDetailActivity : BaseActivity<ActivityUserDetailBinding>(ActivityUserDetailBinding::inflate) {
    private val vm: UserDetailViewModel by viewModels()
    private var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm.id = intent.getIntExtra("id", 0)
        val b = binding
        setupToolbar(b.toolbar, "Detail Akun")
        b.toolbar.inflateMenu(R.menu.menu_edit)
        b.toolbar.setOnMenuItemClickListener {
            startActivity(Intent(this, EditProfilActivity::class.java).putExtra("user_id", vm.id)); true
        }
        val state = StateHelper(b.state, b.content)

        vm.bindCommon(this, ::toast, onBusy = { b.progress.visible(it) }, onDone = { finish() })
        vm.user.observe(this) { res ->
            when (res) {
                Resource.Loading -> if (user == null) state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    state.content()
                    render(res.data)
                }
            }
        }

        b.btnReset.setOnClickListener {
            passwordDialog("Reset Password ${user?.name}", askOld = false) { _, baru -> vm.resetPassword(baru) }
        }
        b.btnStatus.setOnClickListener {
            val u = user ?: return@setOnClickListener
            if (u.status == "aktif") {
                confirm("Nonaktifkan ${u.name}?", "Akun tidak bisa login lagi. Riwayat absen dan gaji tetap tersimpan.", "Nonaktifkan") {
                    vm.setStatus("nonaktif")
                }
            } else {
                vm.setStatus("aktif")
            }
        }
        b.btnSetujui.setOnClickListener { vm.approve() }
        b.btnTolak.setOnClickListener {
            confirm("Tolak pendaftaran?", "Akun pendaftar akan dihapus.", "Tolak") { vm.reject() }
        }
        b.btnAturJadwal.setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java).putExtra("user_id", vm.id))
        }
    }

    override fun onResume() {
        super.onResume()
        vm.load()
    }

    private fun render(u: User) {
        user = u
        val b = binding
        b.ivFoto.loadFoto(u.fotoUrl, circle = true)
        b.tvNama.text = u.name
        b.tvUsername.text = "@${u.username}  ·  ${if (u.role == "owner") "Owner" else "Karyawan"}"
        b.tvStatus.text = statusLabel(u.status)
        b.tvStatus.setTextColor(statusColor(u.status))
        b.tvMasuk.text = "Tanggal masuk: ${Format.tanggalPendek(u.tanggalMasuk)}"

        val self = u.id == SessionManager.userId
        val menunggu = u.status == "menunggu"
        b.approveActions.visible(menunggu)
        b.accountActions.visible(!menunggu)
        b.btnStatus.visible(!self)
        b.btnStatus.text = if (u.status == "aktif") "Nonaktifkan Akun" else "Aktifkan Lagi"

        b.jadwalSection.visible(u.role == "karyawan" && !menunggu)
        b.btnAturJadwal.visible(u.status == "aktif")
        val jadwal = u.jadwal.orEmpty()
        b.tvJadwalKosong.visible(jadwal.isEmpty())
        b.jadwalList.removeAllViews()
        jadwal.forEach { j ->
            val row = ItemJadwalBinding.inflate(layoutInflater, b.jadwalList, true)
            row.bindJadwal(j)
            row.btnDelete.visible(j.status != "hadir")
            row.btnDelete.setOnClickListener {
                confirm("Hapus jadwal?", "${Format.tanggal(j.tanggal)} · ${j.shift?.nama}", "Hapus") { vm.deleteJadwal(j.id) }
            }
        }
    }
}
