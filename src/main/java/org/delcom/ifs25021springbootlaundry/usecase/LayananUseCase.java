package org.delcom.ifs25021springbootlaundry.usecase;

import org.delcom.ifs25021springbootlaundry.domain.entity.Layanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IRepository;
import java.util.List;

public class LayananUseCase {
    private final IRepository<Layanan, Long> repo;

    public LayananUseCase(IRepository<Layanan, Long> repo) { this.repo = repo; }

    public List<Layanan> cari(String kata, String jenis) {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        return repo.findAll().stream()
            .filter(l -> l.getNama().toLowerCase().contains(k))
            .filter(l -> jenis == null || l.getJenis().equals(jenis))
            .toList();
    }

    public Layanan simpan(User pelaku, Long id, String nama, String jenis, Double tarif) {
        wajibAdmin(pelaku);
        if (jenis == null || tarif == null) throw new ValidationException("Jenis dan tarif wajib diisi");
        return repo.save(Layanan.of(jenis, id, nama, tarif));
    }

    public void hapus(User pelaku, Long id) {
        wajibAdmin(pelaku);
        repo.deleteById(id);
    }

    private static void wajibAdmin(User u) {
        if (u == null || u.role() != Role.ADMIN) throw new ValidationException("Hanya admin yang boleh mengubah");
    }
}
