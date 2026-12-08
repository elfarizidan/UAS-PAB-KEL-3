package com.example.uas_kel3.data.remote

// Nama field camelCase; Gson memetakan ke snake_case JSON (lihat ApiClient).
// Semua parameter punya default agar Gson memakai konstruktor tanpa argumen.

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)

data class User(
    val id: Int = 0,
    val name: String = "",
    val username: String = "",
    val role: String = "",
    val status: String = "",
    val fotoUrl: String? = null,
    val tanggalMasuk: String? = null,
    val createdAt: String? = null,
    val izinMenungguCount: Int = 0,
    val jadwal: List<Jadwal>? = null,
)

data class LoginData(
    val token: String = "",
    val user: User = User(),
)

data class Menu(
    val id: Int = 0,
    val nama: String = "",
    val deskripsi: String? = null,
    val harga: Long = 0,
    val stok: Int = 0,
    val fotoUrl: String? = null,
)

data class Penjualan(
    val id: Int = 0,
    val tanggal: String = "",
    val status: String = "",
    val total: Long = 0,
    val totalTerjual: Int? = null,
    val ditutupPada: String? = null,
    val detail: List<PenjualanDetail>? = null,
    val penutup: User? = null,
) {
    val isTutup: Boolean get() = status == "tutup"
}

data class PenjualanDetail(
    val id: Int = 0,
    val menuId: Int = 0,
    val harga: Long = 0,
    val qtyBawa: Int = 0,
    val qtyTerjual: Int = 0,
    val subtotal: Long = 0,
    val sisa: Int = 0,
    val menu: Menu? = null,
)

data class PenjualanItem(val menuId: Int, val qtyTerjual: Int)

data class PenjualanBody(val items: List<PenjualanItem>)

data class Shift(
    val id: Int = 0,
    val nama: String = "",
    val jamMulai: String = "",
    val jamSelesai: String = "",
    val gaji: Long = 0,
) {
    val jam: String get() = "$jamMulai - $jamSelesai"
}

data class Jadwal(
    val id: Int = 0,
    val userId: Int = 0,
    val shiftId: Int = 0,
    val tanggal: String = "",
    val status: String = "",
    val checkinAt: String? = null,
    val gajiShift: Long? = null,
    val shift: Shift? = null,
    val user: User? = null,
    val pengajuan: List<Pengajuan>? = null,
)

data class JadwalBody(val userId: Int, val shiftId: Int, val tanggal: List<String>)

data class JadwalDibuat(
    val dibuat: List<Jadwal> = emptyList(),
    val dilewati: List<String> = emptyList(),
)

data class Pengajuan(
    val id: Int = 0,
    val jadwalId: Int = 0,
    val jenis: String = "",
    val alasan: String = "",
    val status: String = "",
    val jadwal: Jadwal? = null,
    val pemutus: User? = null,
)

data class Gaji(
    val id: Int = 0,
    val userId: Int = 0,
    val tanggal: String = "",
    val gajiPokok: Long = 0,
    val bonus: Long = 0,
    val keteranganBonus: String? = null,
    val total: Long = 0,
    val status: String = "",
    val dibayarPada: String? = null,
    val user: User? = null,
    val jadwal: List<Jadwal>? = null,
) {
    val isDibayar: Boolean get() = status == "sudah"
}

data class Saldo(
    val saldo: Long = 0,
    val totalPemasukan: Long = 0,
    val totalPengeluaran: Long = 0,
)

data class Transaksi(
    val id: Int = 0,
    val tanggal: String = "",
    val jenis: String = "",
    val deskripsi: String = "",
    val nominal: Long = 0,
    val sumber: String = "",
) {
    val isPemasukan: Boolean get() = jenis == "pemasukan"
    val isManual: Boolean get() = sumber == "manual"
}

data class QrData(
    val token: String = "",
    val berlakuSampai: String = "",
    val sisaDetik: Long = 0,
)
