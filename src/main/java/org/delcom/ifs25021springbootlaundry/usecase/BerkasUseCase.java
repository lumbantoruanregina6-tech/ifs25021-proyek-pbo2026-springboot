package org.delcom.ifs25021springbootlaundry.usecase;

import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IBerkasRepository;
import org.delcom.ifs25021springbootlaundry.domain.repository.IFileStorage;
import java.util.Optional;

public class BerkasUseCase {
    private final IFileStorage storage;
    private final IBerkasRepository repo;

    public BerkasUseCase(IFileStorage storage, IBerkasRepository repo) {
        this.storage = storage;
        this.repo = repo;
    }

    public void ubahFoto(User user, String namaAsli, byte[] isi) {
        repo.simpanFotoUser(user.id(), storage.simpan(namaAsli, isi));
    }

    public Optional<String> foto(User user) {
        return repo.fotoUser(user.id()).flatMap(storage::dataUri);
    }

    public void ubahGambarLayanan(User pelaku, Long layananId, String namaAsli, byte[] isi) {
        if (pelaku == null || pelaku.role() != Role.ADMIN)
            throw new ValidationException("Hanya admin yang boleh mengubah");
        repo.simpanGambarLayanan(layananId, storage.simpan(namaAsli, isi));
    }

    public Optional<String> gambarLayanan(Long layananId) {
        return repo.gambarLayanan(layananId).flatMap(storage::dataUri);
    }
}
