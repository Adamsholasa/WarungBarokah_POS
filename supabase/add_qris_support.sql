-- ============================================================================
-- Migrasi Tambahan: Dukungan Metode Pembayaran QRIS Statis & Tunai
-- Jalankan di SQL Editor Supabase jika tabel `transaksi` sudah dibuat sebelumnya.
-- ============================================================================

ALTER TABLE public.transaksi
    ADD COLUMN IF NOT EXISTS metode_pembayaran VARCHAR NOT NULL DEFAULT 'TUNAI';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'transaksi_metode_pembayaran_check'
    ) THEN
        ALTER TABLE public.transaksi
            ADD CONSTRAINT transaksi_metode_pembayaran_check
            CHECK (metode_pembayaran IN ('TUNAI', 'QRIS'));
    END IF;
END $$;
