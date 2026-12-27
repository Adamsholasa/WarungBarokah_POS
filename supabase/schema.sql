-- ============================================================================
-- Skema Basis Data Relasional PostgreSQL (Supabase)
-- Aplikasi POS "Warung Barokah Bu'de Nita"
-- Selaras dengan PRD v1.0 (KF-06) & Proposal Skripsi UNUSU
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. TABEL PENGGUNA (Profil Operator Kasir / Pemilik Warung)
--    Merujuk langsung ke auth.users(id) tanpa menyimpan kata sandi.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.pengguna (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email VARCHAR NOT NULL,
    nama_lengkap VARCHAR NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Sinkronisasi otomatis profil pengguna saat akun dibuat developer di Dashboard Supabase
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
    INSERT INTO public.pengguna (id, email, nama_lengkap)
    VALUES (
        NEW.id,
        COALESCE(NEW.email, ''),
        COALESCE(NEW.raw_user_meta_data->>'nama_lengkap', split_part(COALESCE(NEW.email, 'operator'), '@', 1))
    )
    ON CONFLICT (id) DO NOTHING;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW
    EXECUTE FUNCTION public.handle_new_user();

-- ----------------------------------------------------------------------------
-- 2. TABEL KATEGORI (4 Kategori Tetap)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.kategori (
    id SERIAL PRIMARY KEY,
    nama_kategori VARCHAR UNIQUE NOT NULL
);

-- ----------------------------------------------------------------------------
-- 3. TABEL MENU (Master Menu Warung & Kue Titipan)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.menu (
    id SERIAL PRIMARY KEY,
    kategori_id INT NOT NULL REFERENCES public.kategori(id) ON DELETE RESTRICT,
    nama_menu VARCHAR NOT NULL,
    harga NUMERIC NOT NULL CHECK (harga > 0),
    is_titipan BOOLEAN NOT NULL DEFAULT false,
    is_aktif BOOLEAN NOT NULL DEFAULT true,
    foto_url TEXT NULL
);

CREATE INDEX IF NOT EXISTS idx_menu_kategori_id ON public.menu(kategori_id);
CREATE INDEX IF NOT EXISTS idx_menu_is_aktif ON public.menu(is_aktif);

-- ----------------------------------------------------------------------------
-- 4. TABEL TRANSAKSI (Header Penjualan Tunai Kasir)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.transaksi (
    id BIGSERIAL PRIMARY KEY,
    kode_transaksi VARCHAR UNIQUE NOT NULL,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    metode_pembayaran VARCHAR NOT NULL DEFAULT 'TUNAI' CHECK (metode_pembayaran IN ('TUNAI', 'QRIS')),
    total_tagihan NUMERIC NOT NULL CHECK (total_tagihan > 0),
    nominal_bayar NUMERIC NOT NULL CHECK (nominal_bayar >= total_tagihan),
    kembalian NUMERIC NOT NULL CHECK (kembalian >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Indeks tanggal untuk kecepatan query riwayat & rekapitulasi harian
CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON public.transaksi(tanggal);

-- ----------------------------------------------------------------------------
-- 5. TABEL DETAIL_TRANSAKSI (Rincian Item per Transaksi)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.detail_transaksi (
    id BIGSERIAL PRIMARY KEY,
    transaksi_id BIGINT NOT NULL REFERENCES public.transaksi(id) ON DELETE CASCADE,
    menu_id INT NOT NULL REFERENCES public.menu(id) ON DELETE RESTRICT,
    jumlah INT NOT NULL CHECK (jumlah > 0),
    harga_satuan NUMERIC NOT NULL CHECK (harga_satuan > 0),
    subtotal NUMERIC NOT NULL CHECK (subtotal > 0)
);

CREATE INDEX IF NOT EXISTS idx_detail_transaksi_transaksi_id ON public.detail_transaksi(transaksi_id);
CREATE INDEX IF NOT EXISTS idx_detail_transaksi_menu_id ON public.detail_transaksi(menu_id);

-- ----------------------------------------------------------------------------
-- 6. TABEL PENGELUARAN (Pengeluaran Belanja Operasional Harian)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.pengeluaran (
    id BIGSERIAL PRIMARY KEY,
    tanggal DATE NOT NULL DEFAULT CURRENT_DATE,
    keterangan TEXT NOT NULL CHECK (length(trim(keterangan)) > 0),
    jumlah_biaya NUMERIC NOT NULL CHECK (jumlah_biaya > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Indeks tanggal untuk kecepatan query pengeluaran & rekapitulasi harian
CREATE INDEX IF NOT EXISTS idx_pengeluaran_tanggal ON public.pengeluaran(tanggal);

-- ============================================================================
-- KEBIJAKAN KEAMANAN: ROW LEVEL SECURITY (RLS) KHUSUS PERAN 'authenticated'
-- Akses anonim ('anon') ditolak sepenuhnya.
-- ============================================================================

ALTER TABLE public.pengguna ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.kategori ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.menu ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.transaksi ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.detail_transaksi ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pengeluaran ENABLE ROW LEVEL SECURITY;

-- Kebijakan Tabel pengguna
DROP POLICY IF EXISTS "authenticated_all_pengguna" ON public.pengguna;
CREATE POLICY "authenticated_all_pengguna"
    ON public.pengguna
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- Kebijakan Tabel kategori
DROP POLICY IF EXISTS "authenticated_all_kategori" ON public.kategori;
CREATE POLICY "authenticated_all_kategori"
    ON public.kategori
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- Kebijakan Tabel menu
DROP POLICY IF EXISTS "authenticated_all_menu" ON public.menu;
CREATE POLICY "authenticated_all_menu"
    ON public.menu
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- Kebijakan Tabel transaksi
DROP POLICY IF EXISTS "authenticated_all_transaksi" ON public.transaksi;
CREATE POLICY "authenticated_all_transaksi"
    ON public.transaksi
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- Kebijakan Tabel detail_transaksi
DROP POLICY IF EXISTS "authenticated_all_detail_transaksi" ON public.detail_transaksi;
CREATE POLICY "authenticated_all_detail_transaksi"
    ON public.detail_transaksi
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- Kebijakan Tabel pengeluaran
DROP POLICY IF EXISTS "authenticated_all_pengeluaran" ON public.pengeluaran;
CREATE POLICY "authenticated_all_pengeluaran"
    ON public.pengeluaran
    FOR ALL
    TO authenticated
    USING (auth.role() = 'authenticated')
    WITH CHECK (auth.role() = 'authenticated');

-- ============================================================================
-- SUPABASE STORAGE: BUCKET 'menu-images'
-- Unggah, ubah, dan hapus file hanya diizinkan untuk pengguna 'authenticated'.
-- ============================================================================

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'menu-images',
    'menu-images',
    true,
    5242880, -- Maksimal 5 MB per foto menu
    ARRAY['image/jpeg', 'image/png', 'image/webp']
)
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

DROP POLICY IF EXISTS "authenticated_select_menu_images" ON storage.objects;
CREATE POLICY "authenticated_select_menu_images"
    ON storage.objects
    FOR SELECT
    TO authenticated
    USING (bucket_id = 'menu-images' AND auth.role() = 'authenticated');

DROP POLICY IF EXISTS "authenticated_insert_menu_images" ON storage.objects;
CREATE POLICY "authenticated_insert_menu_images"
    ON storage.objects
    FOR INSERT
    TO authenticated
    WITH CHECK (bucket_id = 'menu-images' AND auth.role() = 'authenticated');

DROP POLICY IF EXISTS "authenticated_update_menu_images" ON storage.objects;
CREATE POLICY "authenticated_update_menu_images"
    ON storage.objects
    FOR UPDATE
    TO authenticated
    USING (bucket_id = 'menu-images' AND auth.role() = 'authenticated')
    WITH CHECK (bucket_id = 'menu-images' AND auth.role() = 'authenticated');

DROP POLICY IF EXISTS "authenticated_delete_menu_images" ON storage.objects;
CREATE POLICY "authenticated_delete_menu_images"
    ON storage.objects
    FOR DELETE
    TO authenticated
    USING (bucket_id = 'menu-images' AND auth.role() = 'authenticated');

-- ============================================================================
-- DATA SEED AWAL: 4 KATEGORI TETAP & CONTOH MENU SARAPAN WARUNG
-- Bersifat idempoten (aman dijalankan ulang tanpa duplikasi).
-- ============================================================================

INSERT INTO public.kategori (nama_kategori)
VALUES
    ('Sarapan Olahan'),
    ('Tambahan / Lauk'),
    ('Aneka Kue'),
    ('Kue Titipan')
ON CONFLICT (nama_kategori) DO NOTHING;

-- Contoh Menu Awal: Kategori 'Sarapan Olahan' (dengan foto WebP ringan dari aset warung)
INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, false, true, v.foto_url
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Lontong Sayur', 8000, 'https://lh3.googleusercontent.com/d/1VHTBYs4Qov_7kSNW6OUBbv4z6y4sDe12=w400-rw'),
        ('Lontong Pecal', 8000, 'https://lh3.googleusercontent.com/d/1eMdIgOvypAphxvQeSaZ9R7MZgfgRmSui=w400-rw'),
        ('Lontong Sate Tubruk Ayam', 8000, 'https://lh3.googleusercontent.com/d/1Xz7DmJ3LaTfAN7lcUPZM24_wNBSUiBR6=w400-rw'),
        ('Nasi Uduk', 8000, 'https://lh3.googleusercontent.com/d/1zJQKijYvvQJsnDvMuNifcD4yuF8ojnUG=w400-rw')
) AS v(nama_menu, harga, foto_url)
WHERE k.nama_kategori = 'Sarapan Olahan'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu AND m.kategori_id = k.id
  );

-- Contoh Menu Awal: Kategori 'Tambahan / Lauk'
INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, false, true, v.foto_url
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Telur', 4000, 'https://lh3.googleusercontent.com/d/1J9VwcZkq4W-vaDeInY8VIRPJv7v29F0m=w400-rw'),
        ('Bakwan', 1000, 'https://lh3.googleusercontent.com/d/1PX2g0fzcThpXWAwkEPTNZ1Go9eRIyQFK=w400-rw'),
        ('Perkedel Kentang', 1000, 'https://lh3.googleusercontent.com/d/19ihw5JanwjuSbbM7V7Zd69TIzXs7LTAy=w400-rw'),
        ('Kerupuk', 2000, NULL)
) AS v(nama_menu, harga, foto_url)
WHERE k.nama_kategori = 'Tambahan / Lauk'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu AND m.kategori_id = k.id
  );

-- Contoh Menu Awal: Kategori 'Aneka Kue' (Olahan Warung Sendiri)
INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, false, true, NULL
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Kue Lapis', 2000)
) AS v(nama_menu, harga)
WHERE k.nama_kategori = 'Aneka Kue'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu AND m.kategori_id = k.id
  );

-- Contoh Menu Awal: Kategori 'Kue Titipan' (Titipan Pihak Ketiga)
INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, true, true, v.foto_url
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Risol Rogut Sayur Segar', 1000, 'https://lh3.googleusercontent.com/d/1Q7Jl4UCshap4WgYBgHACPiwVFhKpl2X4=w400-rw'),
        ('Donat Gula', 1000, 'https://lh3.googleusercontent.com/d/13jcZpIiypDqH3cfWEf0cZVNRo8iMAsmI=w400-rw')
) AS v(nama_menu, harga, foto_url)
WHERE k.nama_kategori = 'Kue Titipan'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu AND m.kategori_id = k.id
  );
