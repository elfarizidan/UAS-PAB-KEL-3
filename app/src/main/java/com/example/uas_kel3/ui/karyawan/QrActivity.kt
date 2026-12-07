package com.example.uas_kel3.ui.karyawan

import android.graphics.Bitmap
import android.os.Bundle
import android.os.CountDownTimer
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.uas_kel3.data.remote.QrData
import com.example.uas_kel3.data.repository.AbsenRepository
import com.example.uas_kel3.databinding.ActivityQrBinding
import com.example.uas_kel3.ui.common.BaseActivity
import com.example.uas_kel3.ui.common.BaseViewModel
import com.example.uas_kel3.ui.common.StateHelper
import com.example.uas_kel3.ui.common.bindCommon
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.Resource
import com.example.uas_kel3.util.confirm
import com.example.uas_kel3.util.toast
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class QrViewModel : BaseViewModel() {
    private val repo = AbsenRepository()
    private val _qr = MutableLiveData<Resource<QrData>>()
    val qr: LiveData<Resource<QrData>> = _qr

    /** Waktu (elapsedRealtime) saat data diterima, untuk menghitung mundur sisa detik. */
    var receivedAt = 0L

    fun load() = _qr.load { repo.qr() }
    fun refresh() = act({ repo.refreshQr() }) { _qr.value = Resource.Success(it) }
}

/** Layar QR absen milik owner: QR besar, hitung mundur masa berlaku, tombol refresh. */
class QrActivity : BaseActivity<ActivityQrBinding>(ActivityQrBinding::inflate) {
    private val vm: QrViewModel by viewModels()
    private var timer: CountDownTimer? = null
    private var shownToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setupToolbar(binding.toolbar, "QR Absen")
        val state = StateHelper(binding.state, binding.content)

        vm.bindCommon(this, ::toast, onBusy = { binding.btnRefresh.isEnabled = !it })
        vm.qr.observe(this) { res ->
            when (res) {
                Resource.Loading -> state.loading()
                is Resource.Error -> state.error(res.message) { vm.load() }
                is Resource.Success -> {
                    state.content()
                    show(res.data)
                }
            }
        }
        binding.btnRefresh.setOnClickListener {
            confirm("Refresh QR?", "QR lama langsung tidak berlaku. Karyawan harus scan QR yang baru.", "Refresh") { vm.refresh() }
        }
        if (vm.qr.value == null) vm.load()
    }

    private fun show(data: QrData) {
        if (data.token != shownToken) {
            vm.receivedAt = android.os.SystemClock.elapsedRealtime()
            shownToken = data.token
            binding.ivQr.setImageBitmap(qrBitmap(data.token))
        }
        binding.tvBerlaku.text = "Berlaku sampai ${Format.tanggalPendek(data.berlakuSampai)} ${Format.jam(data.berlakuSampai)}"

        val elapsed = (android.os.SystemClock.elapsedRealtime() - vm.receivedAt) / 1000
        val remainingMs = (data.sisaDetik - elapsed).coerceAtLeast(0) * 1000
        timer?.cancel()
        timer = object : CountDownTimer(remainingMs, 1000) {
            override fun onTick(ms: Long) {
                binding.tvSisa.text = Format.durasi(ms / 1000)
            }

            override fun onFinish() {
                binding.tvSisa.text = Format.durasi(0)
                vm.load() // server membuat QR baru bila sudah kedaluwarsa
            }
        }.start()
    }

    private fun qrBitmap(token: String): Bitmap = BarcodeEncoder().encodeBitmap(token, BarcodeFormat.QR_CODE, 720, 720)

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
