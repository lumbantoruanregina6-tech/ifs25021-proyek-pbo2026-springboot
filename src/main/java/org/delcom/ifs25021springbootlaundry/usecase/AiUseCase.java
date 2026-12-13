package org.delcom.ifs25021springbootlaundry.usecase;

import org.delcom.ifs25021springbootlaundry.domain.entity.LaporanAi;
import org.delcom.ifs25021springbootlaundry.domain.entity.Pesanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Saran;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IAiClient;
import org.delcom.ifs25021springbootlaundry.domain.repository.ILaporanAiRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AiUseCase {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String JSON_TIDAK_VALID = "Jawaban AI bukan JSON yang valid";

    private final IAiClient ai;
    private final ILaporanAiRepository laporan;

    public AiUseCase(IAiClient ai, ILaporanAiRepository laporan) {
        this.ai = ai;
        this.laporan = laporan;
    }

    /** Mengembalikan daftar saran; kosong bila tidak ada pesanan pada periode tersebut. */
    public List<Saran> analisis(String instruksi, String periode, int hari, List<Pesanan> semua) {
        if (instruksi == null || instruksi.isBlank()) throw new ValidationException("Tulis prompt dulu");
        LocalDateTime batas = LocalDateTime.now().minusDays(hari);
        var data = semua.stream().filter(p -> p.createdAt().isAfter(batas)).toList();
        if (data.isEmpty()) return List.of();
        double total = data.stream().mapToDouble(Pesanan::total).sum();
        var status = data.stream().collect(Collectors.groupingBy(Pesanan::status, Collectors.counting()));
        return urai(ai.tanya("Anda analis usaha laundry. Permintaan admin: " + instruksi.trim() + ". Periode: " + periode + ". Jumlah pesanan: " + data.size()
            + ". Nilai pesanan: Rp " + (long) total + ". Per status: " + status
            + ". Kembalikan HANYA JSON array tanpa markdown berisi tepat 3 objek dengan bentuk "
            + "[{\"judul\":string,\"alasan\":string,\"prioritas\":\"TINGGI\"|\"SEDANG\"|\"RENDAH\"}]. "
            + "Gunakan Bahasa Indonesia."));
    }

    public void simpanSaran(String periode, List<Saran> saran) {
        laporan.simpan(periode, saran.stream()
            .map(s -> "[" + s.prioritas() + "] " + s.judul() + " - " + s.alasan())
            .collect(Collectors.joining("\n")));
    }

    public List<LaporanAi> riwayat() { return laporan.semua(); }

    public String jawab(String pertanyaan) {
        if (pertanyaan == null || pertanyaan.isBlank()) throw new ValidationException("Tulis prompt dulu");
        return ai.tanya(pertanyaan.trim());
    }

    public void simpan(String periode, String isi) {
        laporan.simpan(periode, isi);
    }

    /** Mode USER: tanya-jawab bebas. Hanya pesanan milik pengguna itu yang dikirim ke AI. */
    public String tanyaPelanggan(String pertanyaan, List<Pesanan> pesananSaya) {
        if (pertanyaan == null || pertanyaan.isBlank()) throw new ValidationException("Tulis pertanyaan dulu");
        double total = pesananSaya.stream().mapToDouble(Pesanan::total).sum();
        var status = pesananSaya.stream().collect(Collectors.groupingBy(Pesanan::status, Collectors.counting()));
        return ai.tanya("Anda asisten ramah untuk pelanggan usaha laundry. Jawab singkat dalam Bahasa Indonesia. "
            + "Data pesanan pelanggan ini saja: jumlah " + pesananSaya.size() + ", total Rp " + (long) total
            + ", per status " + status + ". Jangan membahas data pelanggan lain. Pertanyaan: " + pertanyaan.trim());
    }

    private static List<Saran> urai(String teks) {
        int awal = teks.indexOf('[');
        int akhir = teks.lastIndexOf(']');
        if (awal < 0 || akhir < awal) throw new DomainException(JSON_TIDAK_VALID);
        JsonNode simpul;
        try {
            simpul = JSON.readTree(teks.substring(awal, akhir + 1));
        } catch (RuntimeException e) {
            throw new DomainException(JSON_TIDAK_VALID);
        }
        List<Saran> hasil = new ArrayList<>();
        for (JsonNode n : simpul) {
            String judul = n.path("judul").asString().trim();
            String alasan = n.path("alasan").asString().trim();
            String prioritas = n.path("prioritas").asString().trim();
            if (judul.isEmpty() || alasan.isEmpty()) continue;
            hasil.add(new Saran(judul, alasan, prioritas.isEmpty() ? "SEDANG" : prioritas.toUpperCase(Locale.ROOT)));
        }
        if (hasil.isEmpty()) throw new DomainException("AI tidak memberi saran yang valid");
        return hasil;
    }
}