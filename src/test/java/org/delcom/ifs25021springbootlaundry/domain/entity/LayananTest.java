package org.delcom.ifs25021springbootlaundry.domain.entity;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class LayananTest {
    @Test
    void hitungHargaPerJenis() {
        assertEquals(14000, Layanan.of("KILOAN", 1L, "K", 7000).hitungHarga(2));
        assertEquals(50000, Layanan.of("SATUAN", 2L, "S", 25000).hitungHarga(1.5));
        assertEquals(34000, Layanan.of("EXPRESS", 3L, "E", 12000).hitungHarga(2));
    }

    @Test
    void getterLayanan() {
        Layanan l = Layanan.of("EXPRESS", 3L, "Ex", 12000);
        assertEquals(3L, l.getId());
        assertEquals("Ex", l.getNama());
        assertEquals(12000.0, l.getTarif());
        assertEquals("EXPRESS", l.getJenis());
        assertEquals("KILOAN", Layanan.of("KILOAN", null, "K", 1).getJenis());
        assertEquals("SATUAN", Layanan.of("SATUAN", null, "S", 1).getJenis());
    }

    @Test
    void validasiLayanan() {
        assertThrows(ValidationException.class, () -> Layanan.of("KILOAN", 1L, null, 7000));
        assertThrows(ValidationException.class, () -> Layanan.of("KILOAN", 1L, "  ", 7000));
        assertThrows(ValidationException.class, () -> Layanan.of("KILOAN", 1L, "K", 0));
        assertThrows(ValidationException.class, () -> Layanan.of("KILOAN", 1L, "K", Double.NaN)); // BARU
        assertThrows(ValidationException.class, () -> Layanan.of("LAIN", 1L, "K", 7000));
        Layanan l = Layanan.of("KILOAN", 1L, "K", 7000);
        assertThrows(ValidationException.class, () -> l.hitungHarga(0));
        assertThrows(ValidationException.class, () -> l.hitungHarga(Double.NaN)); // BARU
    }

    @Test
    void statusBerikutnya() {
        assertEquals(StatusPesanan.DICUCI, StatusPesanan.DITERIMA.berikutnya());
        assertEquals(StatusPesanan.DISETRIKA, StatusPesanan.DICUCI.berikutnya());
        assertEquals(StatusPesanan.SELESAI, StatusPesanan.DISETRIKA.berikutnya());
        assertEquals(StatusPesanan.DIAMBIL, StatusPesanan.SELESAI.berikutnya());
        assertThrows(ValidationException.class, StatusPesanan.DIAMBIL::berikutnya);
    }

    @Test
    void exceptionDomain() {
        assertInstanceOf(DomainException.class, new EntityNotFoundException("x"));
        assertInstanceOf(DomainException.class, new ValidationException("y"));
        assertEquals("z", new DomainException("z").getMessage());
    }

    @Test
    void recordSaranDanLaporan() {
        var s = new Saran("j", "a", "TINGGI");
        assertEquals("j", s.judul());
        assertEquals("a", s.alasan());
        assertEquals("TINGGI", s.prioritas());
        var now = java.time.LocalDateTime.now();
        var l = new LaporanAi(1L, "p", "i", now);
        assertEquals(1L, l.id());
        assertEquals("p", l.periode());
        assertEquals("i", l.isi());
        assertEquals(now, l.createdAt());
    }
}