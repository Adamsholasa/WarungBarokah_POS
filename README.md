# Aplikasi POS Mobile — Warung Barokah Bu'de Nita

Aplikasi *Point of Sale* (POS) Android native berbasis **Kotlin**, **Jetpack Compose (Material 3)**, arsitektur **MVVM (`StateFlow` + `Repository`)**, dan backend **Supabase Cloud** (PostgreSQL, GoTrue Auth, PostgREST, Storage).

## Ruang Lingkup Fitur
- **KF-01 Autentikasi Operator:** Masuk menggunakan akun operator Supabase Auth, sesi tetap aktif (*auto-login*), dan Keluar (*Logout*) dengan dialog konfirmasi. *(Tanpa halaman Register dan Lupa Password sesuai batasan PRD).*
- **KF-02 Master Menu & Foto:** 4 kategori tetap (`Sarapan Olahan`, `Tambahan / Lauk`, `Aneka Kue`, `Kue Titipan`), status aktif/nonaktif, penanda `is_titipan`, unggah foto opsional via Android Photo Picker terkompresi ke bucket `menu-images`, serta ikon & warna kategori *fallback*.
- **KF-03 Kasir, Pembayaran Tunai & QRIS Statis, serta Riwayat:** Katalog adaptif (2 kolom HP, 3–4 kolom + panel pesanan samping di tablet), keranjang cepat dengan kontrol `+`/`-` langsung di ubin menu, metode pembayaran **Tunai** (tombol pintas *Uang Pas*, *Rp20.000*, *Rp50.000*, *Rp100.000*, kalkulasi kembalian instan) & **QRIS Statis** (`qris_warung.webp`), serta riwayat transaksi harian (detail item & hapus transaksi *cascade*).
- **KF-04 Pengeluaran Kas Harian:** Tambah, ubah, hapus pengeluaran operasional dengan dukungan tanggal mundur.
- **KF-05 Rekapitulasi Keuangan Harian:** Pemasukan kotor, pengeluaran harian, saldo kas bersih, ringkasan omzet Menu Warung vs Kue Titipan, serta rincian item kue titipan terjual.

---

## Panduan Setup Langkah demi Langkah

### 1. Menyiapkan Basis Data di Supabase
1. Buka proyek Supabase Anda di [Supabase Dashboard](https://supabase.com/dashboard).
2. Masuk ke menu **SQL Editor** → **New query**.
3. Salin seluruh isi file [`supabase/schema.sql`](supabase/schema.sql) lalu klik **Run**. *(Jika database sudah dibuat sebelumnya, jalankan juga [`supabase/sync_menu_appscript.sql`](supabase/sync_menu_appscript.sql) dan [`supabase/add_qris_support.sql`](supabase/add_qris_support.sql) di SQL Editor).*
4. Pastikan:
   - 6 tabel (`pengguna`, `kategori`, `menu`, `transaksi`, `detail_transaksi`, `pengeluaran`) terbentuk beserta kebijakan RLS peran `authenticated`.
   - Bucket Storage `menu-images` tersedia di menu **Storage**.
   - 4 kategori tetap dan contoh menu sarapan awal sudah terisi di tabel `kategori` dan `menu`.

### 2. Membuat Akun Operator Kasir di Supabase Auth
1. Di Supabase Dashboard, buka **Authentication** → **Users**.
2. Klik **Add user** → **Create new user**.
3. Masukkan **Email** dan **Password** untuk operator warung, centang **Auto Confirm User**, lalu simpan.
4. Trigger database `on_auth_user_created` akan otomatis menyinkronkan profil akun ke tabel `public.pengguna`.

### 3. Mengisi Kredensial di `local.properties`
1. Ambil **Project URL** dan **anon public key** di Supabase Dashboard → **Project Settings** → **API**.
2. Salin [`local.properties.example`](local.properties.example) menjadi `local.properties` di root proyek (jika belum ada), lalu isi:
   ```properties
   sdk.dir=D\:\\SDK
   SUPABASE_URL=https://kode-proyek-anda.supabase.co
   SUPABASE_ANON_KEY=eyJhbGciOi...kunci-anon-anda
   ```
3. Kredensial ini akan otomatis dibaca oleh Gradle ke `BuildConfig.SUPABASE_URL` dan `BuildConfig.SUPABASE_ANON_KEY` tanpa di-hardcode di kode sumber.

### 4. Build, Uji Unit, dan Install APK ke Android
Jalankan perintah berikut dari root proyek (Windows PowerShell):

```powershell
# Menjalankan unit test logika inti POS dan build APK Debug
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon

# (Opsional) Install langsung ke HP/Tablet Android yang terhubung via USB Debugging
.\gradlew.bat installDebug --no-daemon
```

File APK hasil build tersedia di:
`app/build/outputs/apk/debug/app-debug.apk`

Anda juga dapat membuka folder proyek ini langsung menggunakan **Android Studio**, menunggu Gradle Sync selesai, lalu menekan tombol **Run** (`Shift + F10`) ke perangkat Android fisik (`minSdk 26` / Android 8.0+).

### 5. Checklist Pengujian Black Box
Gunakan dokumen [`docs/BLACK_BOX_TESTING.md`](docs/BLACK_BOX_TESTING.md) untuk mencatat hasil eksekusi pengujian `UJI-01` s.d. `UJI-11`.
