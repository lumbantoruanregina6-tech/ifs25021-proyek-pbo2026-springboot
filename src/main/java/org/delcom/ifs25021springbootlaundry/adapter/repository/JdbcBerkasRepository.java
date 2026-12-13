package org.delcom.ifs25021springbootlaundry.adapter.repository;

import org.delcom.ifs25021springbootlaundry.domain.repository.IBerkasRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JdbcBerkasRepository implements IBerkasRepository {
    private final JdbcClient db;

    public JdbcBerkasRepository(JdbcClient db) { this.db = db; }

    @Override
    public void simpanFotoUser(long userId, String path) {
        db.sql("UPDATE users SET photo_path = ? WHERE id = ?").param(path).param(userId).update();
    }

    @Override
    public Optional<String> fotoUser(long userId) {
        return db.sql("SELECT photo_path FROM users WHERE id = ?").param(userId).query(String.class).list()
            .stream().filter(Objects::nonNull).findFirst();
    }

    @Override
    public void simpanGambarLayanan(long layananId, String path) {
        db.sql("UPDATE layanan SET image_path = ? WHERE id = ?").param(path).param(layananId).update();
    }

    @Override
    public Optional<String> gambarLayanan(long layananId) {
        return db.sql("SELECT image_path FROM layanan WHERE id = ?").param(layananId).query(String.class).list()
            .stream().filter(Objects::nonNull).findFirst();
    }
}
