package com.example.uas_kel3.data.repository

import com.example.uas_kel3.data.remote.JadwalBody
import com.example.uas_kel3.data.remote.PenjualanBody
import com.example.uas_kel3.data.remote.PenjualanItem
import java.io.File

class AuthRepository : BaseRepository() {
    suspend fun login(username: String, password: String) =
        call { login(mapOf("username" to username, "password" to password, "device_name" to "android")) }

    suspend fun register(name: String, username: String, password: String) = call {
        register(mapOf("name" to name, "username" to username, "password" to password, "password_confirmation" to password))
    }

    suspend fun logout() = call { logout() }
    suspend fun me() = call { me() }

    suspend fun updateMe(name: String, username: String, foto: File?) = call {
        updateMe(mapOf("_method" to "PUT", "name" to name, "username" to username).toParts(), foto.toFotoPart())
    }

    suspend fun updatePassword(lama: String, baru: String) = call {
        updatePassword(mapOf("password_lama" to lama, "password" to baru, "password_confirmation" to baru))
    }
}

class UserRepository : BaseRepository() {
    suspend fun list(role: String? = null, status: String? = null, q: String? = null) = call { users(role, status, q) }
    suspend fun detail(id: Int) = call { user(id) }

    suspend fun create(role: String, name: String, username: String, password: String, tanggalMasuk: String?, foto: File?) = call {
        createUser(
            mapOf(
                "role" to role, "name" to name, "username" to username, "password" to password,
                "password_confirmation" to password, "tanggal_masuk" to tanggalMasuk,
            ).toParts(),
            foto.toFotoPart(),
        )
    }

    suspend fun update(id: Int, name: String, username: String, tanggalMasuk: String?, foto: File?) = call {
        updateUser(
            id,
            mapOf("_method" to "PUT", "name" to name, "username" to username, "tanggal_masuk" to tanggalMasuk).toParts(),
            foto.toFotoPart(),
        )
    }

    suspend fun resetPassword(id: Int, password: String) =
        call { resetPassword(id, mapOf("password" to password, "password_confirmation" to password)) }

    suspend fun approve(id: Int) = call { approveUser(id) }
    suspend fun reject(id: Int) = call { rejectUser(id) }
    suspend fun setStatus(id: Int, status: String) = call { updateUserStatus(id, mapOf("status" to status)) }
}

class MenuRepository : BaseRepository() {
    suspend fun list(q: String? = null) = call { menus(q) }
    suspend fun detail(id: Int) = call { menu(id) }

    private fun fields(nama: String, deskripsi: String, harga: Long, stok: Int) = mapOf(
        "nama" to nama, "deskripsi" to deskripsi, "harga" to harga.toString(), "stok" to stok.toString(),
    )

    suspend fun create(nama: String, deskripsi: String, harga: Long, stok: Int, foto: File?) =
        call { createMenu(fields(nama, deskripsi, harga, stok).toParts(), foto.toFotoPart()) }

    suspend fun update(id: Int, nama: String, deskripsi: String, harga: Long, stok: Int, foto: File?) =
        call { updateMenu(id, (fields(nama, deskripsi, harga, stok) + ("_method" to "PUT")).toParts(), foto.toFotoPart()) }

    suspend fun updateStok(id: Int, stok: Int) = call { updateStok(id, mapOf("stok" to stok)) }
    suspend fun delete(id: Int) = call { deleteMenu(id) }
}

class PenjualanRepository : BaseRepository() {
    suspend fun hariIni() = call { penjualanHariIni() }
    suspend fun simpan(items: List<PenjualanItem>) = call { simpanPenjualan(PenjualanBody(items)) }
    suspend fun tutup() = call { tutupToko() }
    suspend fun riwayat() = call { riwayatPenjualan() }
    suspend fun detail(id: Int) = call { penjualan(id) }
}

class ShiftRepository : BaseRepository() {
    suspend fun list() = call { shifts() }

    private fun fields(nama: String, mulai: String, selesai: String, gaji: Long) =
        mapOf("nama" to nama, "jam_mulai" to mulai, "jam_selesai" to selesai, "gaji" to gaji)

    suspend fun create(nama: String, mulai: String, selesai: String, gaji: Long) = call { createShift(fields(nama, mulai, selesai, gaji)) }
    suspend fun update(id: Int, nama: String, mulai: String, selesai: String, gaji: Long) =
        call { updateShift(id, fields(nama, mulai, selesai, gaji)) }
    suspend fun delete(id: Int) = call { deleteShift(id) }
}

class JadwalRepository : BaseRepository() {
    suspend fun list(userId: Int? = null, dari: String? = null, sampai: String? = null) = call { jadwal(userId, dari, sampai) }
    suspend fun create(userId: Int, shiftId: Int, tanggal: List<String>) = call { createJadwal(JadwalBody(userId, shiftId, tanggal)) }
    suspend fun delete(id: Int) = call { deleteJadwal(id) }
    suspend fun mine() = call { myJadwal() }
}

class AbsenRepository : BaseRepository() {
    suspend fun qr() = call { qr() }
    suspend fun refreshQr() = call { refreshQr() }
    suspend fun checkin(token: String) = call { checkin(mapOf("token" to token)) }
}

class IzinRepository : BaseRepository() {
    suspend fun ajukan(jadwalId: Int, jenis: String, alasan: String) =
        call { ajukanIzin(mapOf("jadwal_id" to jadwalId, "jenis" to jenis, "alasan" to alasan)) }
    suspend fun mine() = call { myIzin() }
    suspend fun list(status: String? = null) = call { izin(status) }
    suspend fun approve(id: Int) = call { approveIzin(id) }
    suspend fun reject(id: Int) = call { rejectIzin(id) }
}

class GajiRepository : BaseRepository() {
    suspend fun list(status: String? = null) = call { gaji(status) }
    suspend fun bonus(id: Int, bonus: Long, keterangan: String) =
        call { bonusGaji(id, mapOf("bonus" to bonus, "keterangan_bonus" to keterangan)) }
    suspend fun bayar(id: Int) = call { bayarGaji(id) }
    suspend fun mine() = call { myGaji() }
}

class KeuanganRepository : BaseRepository() {
    suspend fun saldo() = call { saldo() }
    suspend fun list(q: String?, jenis: String?, dari: String?, sampai: String?) = call { transaksi(q, jenis, dari, sampai) }

    private fun fields(tanggal: String, jenis: String, deskripsi: String, nominal: Long) =
        mapOf("tanggal" to tanggal, "jenis" to jenis, "deskripsi" to deskripsi, "nominal" to nominal)

    suspend fun create(tanggal: String, jenis: String, deskripsi: String, nominal: Long) =
        call { createTransaksi(fields(tanggal, jenis, deskripsi, nominal)) }
    suspend fun update(id: Int, tanggal: String, jenis: String, deskripsi: String, nominal: Long) =
        call { updateTransaksi(id, fields(tanggal, jenis, deskripsi, nominal)) }
    suspend fun delete(id: Int) = call { deleteTransaksi(id) }
}
