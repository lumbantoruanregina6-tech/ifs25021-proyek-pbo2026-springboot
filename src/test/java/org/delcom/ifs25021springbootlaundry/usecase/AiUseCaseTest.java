package org.delcom.ifs25021springbootlaundry.usecase;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcLaporanAiRepository;
import org.delcom.ifs25021springbootlaundry.domain.entity.Pesanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Saran;
import org.delcom.ifs25021springbootlaundry.domain.entity.StatusPesanan;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IAiClient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class AiUseCaseTest {
    private static final String JSON_VALID = "```json\n[{\"judul\":\"Tambah mesin\",\"alasan\":\"Antrian panjang\","
        + "\"prioritas\":\"tinggi\"},{\"judul\":\"Promo\",\"alasan\":\"Sepi\"}]\n```";

    private final JdbcLaporanAiRepository laporan = new JdbcLaporanAiRepository(TestDb.baru());

    private static Pesanan pesanan(LocalDateTime waktu) {
        return new Pesanan(1L, 1, 1, 2, 14000, StatusPesanan.DITERIMA, null, waktu);
    }

    private AiUseCase dengan(String balasan) { return new AiUseCase(p -> balasan, laporan); }

    @Test
    void analisisMenghasilkanSaran() {
        var prompt = new AtomicReference<String>();
        IAiClient ai = p -> {
            prompt.set(p);
            return JSON_VALID;
        };
        var data = List.of(pesanan(LocalDateTime.now()), pesanan(LocalDateTime.now().minusDays(40)));
        var hasil = new AiUseCase(ai, laporan).analisis("Rekomendasi operasional", "7 hari terakhir", 7, data);
        assertEquals(2, hasil.size());
        assertEquals(new Saran("Tambah mesin", "Antrian panjang", "TINGGI"), hasil.get(0));
        assertEquals("SEDANG", hasil.get(1).prioritas());
        assertTrue(prompt.get().contains("Jumlah pesanan: 1"));
        assertTrue(prompt.get().contains("Permintaan admin: Rekomendasi operasional"));
    }

    @Test
    void analisisKosongTidakMemanggilAi() {
        var hasil = new AiUseCase(p -> {
            throw new IllegalStateException("tidak boleh dipanggil");
        }, laporan).analisis("Rekomendasi operasional", "7 hari terakhir", 7, List.of(pesanan(LocalDateTime.now().minusDays(40))));
        assertTrue(hasil.isEmpty());
    }

    @Test
    void jawabanAiTidakValid() {
        var data = List.of(pesanan(LocalDateTime.now()));
        assertThrows(DomainException.class, () -> dengan("tidak ada json").analisis("p", "p", 7, data));
        assertThrows(DomainException.class, () -> dengan("] salah urutan [").analisis("p", "p", 7, data));
        assertThrows(DomainException.class, () -> dengan("[ {rusak ]").analisis("p", "p", 7, data));
        assertThrows(DomainException.class, () -> dengan("[{}]").analisis("p", "p", 7, data));
        assertThrows(DomainException.class, () -> dengan("[{\"judul\":\"A\"}]").analisis("p", "p", 7, data));
        assertThrows(DomainException.class, () -> dengan("[{\"alasan\":\"B\"}]").analisis("p", "p", 7, data));
    }

    @Test
    void promptWajibDiisi() {
        var data = List.of(pesanan(LocalDateTime.now()));
        assertThrows(ValidationException.class, () -> dengan("[]").analisis(null, "7 hari terakhir", 7, data));
        assertThrows(ValidationException.class, () -> dengan("[]").analisis("  ", "7 hari terakhir", 7, data));
    }

    @Test
    void simpanDanRiwayat() {
        var uc = dengan("ok");
        uc.simpanSaran("7 hari terakhir", List.of(new Saran("Promo", "Sepi", "SEDANG"), new Saran("Mesin", "Ramai", "TINGGI")));
        var riwayat = uc.riwayat();
        assertEquals(1, riwayat.size());
        assertEquals("[SEDANG] Promo - Sepi\n[TINGGI] Mesin - Ramai", riwayat.get(0).isi());
    }

    @Test
    void jawabMenolakPromptKosong() {
        var uc = dengan("ok");
        assertThrows(ValidationException.class, () -> uc.jawab(null));
        assertThrows(ValidationException.class, () -> uc.jawab("   "));
    }

    @Test
    void jawabMengirimPromptDanMengembalikanJawaban() {
        var prompt = new AtomicReference<String>();
        var uc = new AiUseCase(p -> {
            prompt.set(p);
            return "jawaban AI";
        }, laporan);
        assertEquals("jawaban AI", uc.jawab("  halo  "));
        assertEquals("halo", prompt.get());
    }

    @Test
    void simpanTeksLangsungMasukRiwayat() {
        var uc = dengan("ok");
        uc.simpan("30 hari terakhir", "isi laporan");
        var riwayat = uc.riwayat();
        assertEquals(1, riwayat.size());
        assertEquals("isi laporan", riwayat.get(0).isi());
    }

    @Test
    void tanyaPelangganMenolakPertanyaanKosong() {
        var uc = dengan("ok");
        var data = List.of(pesanan(LocalDateTime.now()));
        assertThrows(ValidationException.class, () -> uc.tanyaPelanggan(null, data));
        assertThrows(ValidationException.class, () -> uc.tanyaPelanggan("   ", data));
    }

    @Test
    void tanyaPelangganHanyaMengirimDataPesananSendiri() {
        var prompt = new AtomicReference<String>();
        var uc = new AiUseCase(p -> {
            prompt.set(p);
            return "jawaban";
        }, laporan);
        var hasil = uc.tanyaPelanggan("  Kapan selesai?  ", List.of(pesanan(LocalDateTime.now())));
        assertEquals("jawaban", hasil);
        assertTrue(prompt.get().contains("jumlah 1"));
        assertTrue(prompt.get().contains("total Rp "));
        assertTrue(prompt.get().contains("Pertanyaan: Kapan selesai?"));
    }
}