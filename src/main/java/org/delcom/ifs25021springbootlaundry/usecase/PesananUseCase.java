package org.delcom.ifs25021springbootlaundry.usecase;

import org.delcom.ifs25021springbootlaundry.domain.entity.Layanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Pesanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.StatusPesanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IRepository;
import java.time.LocalDateTime;
import java.util.List;

public class PesananUseCase {
    private final IRepository<Pesanan, Long> pesanan;
    private final IRepository<Layanan, Long> layanan;

    public PesananUseCase(IRepository<Pesanan, Long> pesanan, IRepository<Layanan, Long> layanan) {
        this.pesanan = pesanan;
        this.layanan = layanan;
    }

    public List<Pesanan> milik(User user) {
        return pesanan.findAll().stream().filter(p -> p.userId() == user.id()).toList();
    }

    public List<Pesanan> semua(User pelaku) {
        if (pelaku == null || pelaku.role() != Role.ADMIN) throw new ValidationException("Khusus admin");
        return pesanan.findAll();
    }

    public Pesanan buat(User user, Long layananId, Double jumlah, String catatan) {
        if (layananId == null || jumlah == null) throw new ValidationException("Layanan dan jumlah wajib diisi");
        Layanan l = layanan.findById(layananId)
            .orElseThrow(() -> new EntityNotFoundException("Layanan tidak ditemukan"));
        return pesanan.save(new Pesanan(null, layananId, user.id(), jumlah, l.hitungHarga(jumlah),
            StatusPesanan.DITERIMA, catatan, LocalDateTime.now()));
    }

    public Pesanan maju(User user, Long id) {
        Pesanan p = cariMilik(user, id);
        return pesanan.save(new Pesanan(p.id(), p.layananId(), p.userId(), p.jumlah(), p.total(),
            p.status().berikutnya(), p.catatan(), p.createdAt()));
    }

    public void hapus(User user, Long id) { pesanan.deleteById(cariMilik(user, id).id()); }

    private Pesanan cariMilik(User user, Long id) {
        return pesanan.findById(id).filter(p -> p.userId() == user.id())
            .orElseThrow(() -> new EntityNotFoundException("Pesanan tidak ditemukan"));
    }
}
