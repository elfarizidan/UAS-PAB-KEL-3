package com.example.uas_kel3.ui.karyawan

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.R
import com.example.uas_kel3.data.remote.Jadwal
import com.example.uas_kel3.data.repository.AbsenRepository
import com.example.uas_kel3.data.repository.IzinRepository
import com.example.uas_kel3.data.repository.JadwalRepository
import com.example.uas_kel3.databinding.DialogIzinBinding
import com.example.uas_kel3.databinding.FragmentAbsenBinding
import com.example.uas_kel3.databinding.ItemJadwalBinding
import com.example.uas_kel3.ui.common.BaseFragment
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Event
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.Validator
import com.example.uas_kel3.util.info
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.toast
import com.example.uas_kel3.util.value
import com.example.uas_kel3.util.visible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class AbsenViewModel : BaseViewModel() {
    private val jadwalRepo = JadwalRepository()
    private val absen = AbsenRepository()
    private val izin = IzinRepository()

    private val _jadwal = MutableLiveData<Resource<List<Jadwal>>>()
    val jadwal: LiveData<Resource<List<Jadwal>>> = _jadwal
    private val _checkin = MutableLiveData<Event<Pair<Boolean, String>>>()
    val checkin: LiveData<Event<Pair<Boolean, String>>> = _checkin

    fun load() = _jadwal.load { jadwalRepo.mine() }

    /** Kirim token hasil scan. Hasil (berhasil/gagal + pesan server) ditampilkan dalam dialog. */
    fun checkin(token: String) = act(
        { absen.checkin(token) },
        quiet = true,
        onError = { _checkin.value = Event(false to it) },
    ) {
        _checkin.value = Event(true to "Shift ${it.shift?.nama}, ${Format.jam(it.checkinAt)}. Gaji ${Format.rupiah(it.gajiShift ?: 0)} tercatat.")
        load()
    }

    fun ajukan(jadwalId: Int, jenis: String, alasan: String) = act({ izin.ajukan(jadwalId, jenis, alasan) }) { load() }
}

/** Tab Absen karyawan: jadwal hari ini, scan QR untuk check-in, list jadwal, ajukan izin/sakit. */
class AbsenFragment : BaseFragment<FragmentAbsenBinding>(FragmentAbsenBinding::inflate) {
    private val vm: AbsenViewModel by viewModels()
    private var started = false

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        result.contents?.let { vm.checkin(it.trim()) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        val state = StateHelper(b.state, b.jadwalList)
        b.tvHariIniTitle.text = "Hari ini, ${Format.tanggal(Format.today())}"
        b.swipe.setColorSchemeResources(R.color.primary)
        b.swipe.setOnRefreshListener { vm.load() }

        vm.bindCommon(viewLifecycleOwner, { requireContext().toast(it) }, onBusy = {
            b.progress.visible(it)
            b.btnScan.isEnabled = !it
        })
        // Hasil check-in tampil sebagai dialog (pesan aksi lain sebagai toast).
        vm.checkin.observe(viewLifecycleOwner) { event ->
            event.getIfNotHandled()?.let { (ok, msg) ->
                requireContext().info(if (ok) "Check-in berhasil" else "Check-in gagal", msg)
            }
        }
        vm.jadwal.observe(viewLifecycleOwner) { res ->
            b.swipe.isRefreshing = false
            when (res) {
                Resource.Loading -> if (b.jadwalList.childCount == 0) state.loading()
                is Resource.Error -> {
                    state.error(res.message) { vm.load() }
                    b.tvHariIni.text = "-"
                }
                is Resource.Success -> {
                    state.list(res.data, "Belum ada jadwal shift.")
                    render(res.data)
                }
            }
        }

        b.btnScan.setOnClickListener {
            scanner.launch(
                ScanOptions()
                    .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt("Arahkan kamera ke QR absen di HP owner")
                    .setBeepEnabled(false)
                    .setOrientationLocked(false),
            )
        }
    }

    private fun render(list: List<Jadwal>) {
        val b = binding
        val today = Format.today()
        val hariIni = list.filter { it.tanggal == today }
        b.tvHariIni.text = if (hariIni.isEmpty()) {
            "Tidak ada shift hari ini."
        } else {
            hariIni.joinToString("\n") { "${it.shift?.nama} (${it.shift?.jam}) — ${statusLabel(it.status)}" }
        }

        b.jadwalList.removeAllViews()
        list.sortedByDescending { it.tanggal }.forEach { j ->
            val row = ItemJadwalBinding.inflate(layoutInflater, b.jadwalList, true)
            row.bindJadwal(j)
            val adaPengajuan = j.pengajuan.orEmpty().any { it.status == "menunggu" || it.status == "disetujui" }
            val bisaAjukan = j.status == "terjadwal" && !adaPengajuan && j.tanggal >= today
            row.btnAction.visible(bisaAjukan)
            row.btnAction.text = "Ajukan Izin / Sakit"
            row.btnAction.setOnClickListener { ajukanDialog(j) }
        }
    }

    private fun ajukanDialog(j: Jadwal) {
        val d = DialogIzinBinding.inflate(layoutInflater)
        d.toggleJenis.check(R.id.btnIzin)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ajukan untuk ${Format.tanggalPendek(j.tanggal)}")
            .setMessage("${j.shift?.nama} (${j.shift?.jam})")
            .setView(d.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim", null)
            .show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val sakit = d.toggleJenis.checkedButtonId == R.id.btnSakit
            val ruleError = aturanPengajuan(j, sakit)
            val ok = Validator().required(d.tilAlasan, "Alasan").isValid()
            when {
                !ok -> Unit
                ruleError != null -> requireContext().toast(ruleError)
                else -> {
                    vm.ajukan(j.id, if (sakit) "sakit" else "izin", d.tilAlasan.editText!!.value)
                    dialog.dismiss()
                }
            }
        }
    }

    /** Cek aturan di HP dulu (server tetap memvalidasi): izin H-1, sakit 4 jam sebelum shift. */
    private fun aturanPengajuan(j: Jadwal, sakit: Boolean): String? {
        val tanggal = LocalDate.parse(j.tanggal)
        return if (sakit) {
            val mulai = runCatching { LocalTime.parse(j.shift?.jamMulai) }.getOrNull() ?: return null
            if (LocalDateTime.now().isAfter(tanggal.atTime(mulai).minusHours(4))) "Sakit paling lambat 4 jam sebelum shift mulai" else null
        } else {
            if (!LocalDate.now().isBefore(tanggal)) "Izin paling lambat H-1 sebelum tanggal shift" else null
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isHidden) vm.load()
        started = true
    }

    override fun refresh() {
        if (started) vm.load()
    }
}
