-- ============================================================================
-- Sinkronisasi Menu Asli Warung Barokah Bu'de Nita (dari Spreadsheet Apps Script)
-- Jalankan script ini di SQL Editor Supabase jika schema.sql sudah pernah dijalankan sebelumnya.
-- Menggunakan URL WebP ringan (=w400-rw, ~16-58 KB per foto) agar cepat dimuat di HP.
-- ============================================================================

-- 1. Perbarui foto & harga menu yang namanya sudah ada di seed awal
UPDATE public.menu
SET harga = 8000,
    foto_url = 'https://lh3.googleusercontent.com/d/1VHTBYs4Qov_7kSNW6OUBbv4z6y4sDe12=w400-rw'
WHERE nama_menu = 'Lontong Sayur';

UPDATE public.menu
SET harga = 8000,
    foto_url = 'https://lh3.googleusercontent.com/d/1zJQKijYvvQJsnDvMuNifcD4yuF8ojnUG=w400-rw'
WHERE nama_menu = 'Nasi Uduk';

UPDATE public.menu
SET harga = 4000,
    foto_url = 'https://lh3.googleusercontent.com/d/1J9VwcZkq4W-vaDeInY8VIRPJv7v29F0m=w400-rw'
WHERE nama_menu = 'Telur';

-- 2. Tambahkan menu asli lainnya dari Google Spreadsheet jika belum ada
INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, false, true, v.foto_url
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Lontong Pecal', 8000, 'https://lh3.googleusercontent.com/d/1eMdIgOvypAphxvQeSaZ9R7MZgfgRmSui=w400-rw'),
        ('Lontong Sate Tubruk Ayam', 8000, 'https://lh3.googleusercontent.com/d/1Xz7DmJ3LaTfAN7lcUPZM24_wNBSUiBR6=w400-rw')
) AS v(nama_menu, harga, foto_url)
WHERE k.nama_kategori = 'Sarapan Olahan'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu
  );

INSERT INTO public.menu (kategori_id, nama_menu, harga, is_titipan, is_aktif, foto_url)
SELECT k.id, v.nama_menu, v.harga, false, true, v.foto_url
FROM public.kategori k
CROSS JOIN (
    VALUES
        ('Bakwan', 1000, 'https://lh3.googleusercontent.com/d/1PX2g0fzcThpXWAwkEPTNZ1Go9eRIyQFK=w400-rw'),
        ('Perkedel Kentang', 1000, 'https://lh3.googleusercontent.com/d/19ihw5JanwjuSbbM7V7Zd69TIzXs7LTAy=w400-rw')
) AS v(nama_menu, harga, foto_url)
WHERE k.nama_kategori = 'Tambahan / Lauk'
  AND NOT EXISTS (
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu
  );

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
      SELECT 1 FROM public.menu m WHERE m.nama_menu = v.nama_menu
  );
