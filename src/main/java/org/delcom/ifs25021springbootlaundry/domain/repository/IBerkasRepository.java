package org.delcom.ifs25021springbootlaundry.domain.repository;

import java.util.Optional;

public interface IBerkasRepository {
    void simpanFotoUser(long userId, String path);
    Optional<String> fotoUser(long userId);
    void simpanGambarLayanan(long layananId, String path);
    Optional<String> gambarLayanan(long layananId);
}
