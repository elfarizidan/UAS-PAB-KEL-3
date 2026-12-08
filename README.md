# Warung Unslop — Aplikasi Android

Aplikasi Android (Kotlin, XML View, MVVM) untuk warung sarapan siap saji "Warung Unslop".
Backend: Laravel di folder `../example-app` (lihat README di sana).

## Menjalankan

1. Nyalakan backend: `docker compose up -d` lalu `php artisan serve` di `example-app`.
2. Buka folder ini di Android Studio, jalankan di emulator.
3. Alamat API bawaan `http://10.0.2.2:8000/api/` (emulator ke localhost PC).
   Untuk HP asli: jalankan `php artisan serve --host=0.0.0.0`, lalu di layar Login tekan
   **Atur server** dan isi `http://<IP-PC>:8000/api/`.

Akun contoh: `owner` / `password` (owner), `budi` / `password` (karyawan aktif),
`rina` / `password` (karyawan menunggu persetujuan).

## Struktur (MVVM)

```
app/src/main/java/com/example/uas_kel3/
├── data/
│   ├── SessionManager.kt        token Sanctum + role (SharedPreferences)
│   ├── remote/                  Retrofit: ApiService, ApiClient, model JSON
│   └── repository/              satu repository per fitur, hasil dibungkus Resource
├── ui/
│   ├── common/                  BaseActivity/Fragment/ViewModel, adapter, state loading/error, pemilih foto
│   ├── auth/                    Splash, Login, Register
│   ├── owner/                   OwnerMainActivity (5 tab)
│   ├── penjualan/               Penjualan hari ini, riwayat, detail
│   ├── menu/                    List menu, form menu + foto
│   ├── karyawan/                List karyawan, detail akun, persetujuan, shift, jadwal,
│   │                            izin/sakit, payroll, QR absen; tab karyawan: Absen, Gaji
│   ├── keuangan/                Saldo, transaksi, form transaksi
│   └── akun/                    Profil, ubah password, logout, buat akun
└── util/                        Resource, format Rupiah/tanggal, validasi form
```

## Navigasi

- Owner: Penjualan, Menu, Karyawan, Keuangan, Akun.
- Karyawan: Absen, Gaji, Akun.

## Library

Retrofit + Gson, OkHttp, Coroutines, ViewModel/LiveData, Coil (gambar),
zxing-android-embedded (buat dan scan QR), Material Components.
