# Warung Barokah POS — Aplikasi Kasir Mobile Android

![Platform](https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Supabase-3ECF8E?logo=supabase&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20StateFlow-blue)

Aplikasi *Point of Sale* (POS) Android native yang dirancang khusus untuk operasional usaha sarapan pagi **Warung Barokah Bu'de Nita**. Dibangun dengan antarmuka **Material 3** yang responsif untuk layar ponsel maupun tablet, serta terintegrasi langsung dengan **Supabase Cloud** sebagai backend.

> **Konteks Proyek:** Aplikasi ini dikembangkan sebagai proyek skripsi S-1 Ilmu Komputer (Universitas Nahdlatul Ulama Sumatera Utara) menggunakan metodologi **Waterfall** dan pengujian **Black Box**.

---

## Fitur Utama

| Kode | Fitur | Deskripsi |
| :--- | :--- | :--- |
| **KF-01** | **Autentikasi Operator** | Login menggunakan Supabase Auth (GoTrue), sesi persisten (*auto-login*), dan logout dengan dialog konfirmasi. *(Tanpa registrasi publik demi keamanan kasir).* |
| **KF-02** | **Master Menu & Foto** | Pengelolaan 4 kategori tetap (`Sarapan Olahan`, `Tambahan / Lauk`, `Aneka Kue`, `Kue Titipan`), status aktif/nonaktif, penanda `is_titipan`, unggah foto terkompresi via Android Photo Picker ke Supabase Storage, serta *fallback* ikon & warna kategori. |
| **KF-03** | **Kasir, Pembayaran & Riwayat** | Katalog adaptif (2 kolom di HP, 3–4 kolom + panel pesanan di tablet), tombol `+`/`-` langsung pada kartu menu, pembayaran **Tunai** (tombol pintas *Uang Pas*, *Rp20.000*, *Rp50.000*, *Rp100.000* & hitung kembalian instan), **QRIS Statis**, serta riwayat transaksi harian (detail & hapus *cascade*). |
| **KF-04** | **Pengeluaran Kas Harian** | Pencatatan, pengubahan, dan penghapusan pengeluaran operasional harian dengan dukungan input tanggal mundur (*backdated*). |
| **KF-05** | **Rekapitulasi Keuangan** | Ringkasan pemasukan kotor, pengeluaran harian, saldo kas bersih, perbandingan omzet **Menu Warung vs Kue Titipan**, serta rincian item titipan terjual. |

---

## Tumpukan Teknologi (*Tech Stack*)

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Arsitektur:** MVVM (`ViewModel`, `StateFlow`, `Repository Pattern`)
- **Backend & Database:** Supabase Cloud (PostgreSQL, Row Level Security, Triggers)
- **Autentikasi:** Supabase GoTrue Auth
- **Penyimpanan Media:** Supabase Storage (`menu-images`) + Android Photo Picker
- **Build System:** Gradle (Kotlin/Groovy DSL), Android Studio

---

## Struktur Proyek Singkat

```text
WarungBarokah_POS/
├── app/                          # Kode sumber aplikasi Android (UI, ViewModel, Repository, Model)
├── docs/
│   └── BLACK_BOX_TESTING.md      # Dokumen skenario & checklist pengujian (UJI-01 s.d. UJI-11)
├── supabase/
│   ├── schema.sql                # Skema tabel, RLS policies, trigger, & seed data awal
│   ├── sync_menu_appscript.sql   # (Opsional) Migrasi sinkronisasi menu
│   └── add_qris_support.sql      # (Opsional) Migrasi dukungan kolom pembayaran QRIS
├── local.properties.example      # Contoh konfigurasi kredensial Supabase
└── README.md
