package com.example.uas_kel3.ui.karyawan

import com.example.uas_kel3.data.remote.Jadwal
import com.example.uas_kel3.databinding.ItemJadwalBinding
import com.example.uas_kel3.util.Format
import com.example.uas_kel3.util.statusColor
import com.example.uas_kel3.util.statusLabel
import com.example.uas_kel3.util.visible

/** Isi kartu jadwal: tanggal, shift, jam, status, info check-in / pengajuan. */
fun ItemJadwalBinding.bindJadwal(j: Jadwal, showUser: Boolean = false) {
    tvTanggal.text = if (showUser) "${j.user?.name ?: "-"}  ·  ${Format.tanggalPendek(j.tanggal)}" else Format.tanggal(j.tanggal)
    tvShift.text = j.shift?.let { "${it.nama}  ·  ${it.jam}" } ?: "Shift dihapus"
    tvStatus.text = statusLabel(j.status)
    tvStatus.setTextColor(root.context.statusColor(j.status))

    val pengajuan = j.pengajuan.orEmpty().maxByOrNull { it.id }
    val extra = when {
        j.status == "hadir" -> "Check-in ${Format.jam(j.checkinAt)}" + (j.gajiShift?.let { "  ·  gaji ${Format.rupiah(it)}" } ?: "")
        pengajuan != null -> "Pengajuan ${pengajuan.jenis}: ${statusLabel(pengajuan.status)} — ${pengajuan.alasan}"
        else -> null
    }
    tvExtra.visible(extra != null)
    tvExtra.text = extra
    btnDelete.visible(false)
    btnAction.visible(false)
}
