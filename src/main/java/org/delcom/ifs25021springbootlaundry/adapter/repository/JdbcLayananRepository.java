package org.delcom.ifs25021springbootlaundry.adapter.repository;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IRepository;
import java.sql.*;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcLayananRepository implements IRepository<Layanan, Long> {
    private final JdbcClient db;
    public JdbcLayananRepository(JdbcClient db) { this.db = db; }

    @Override
    public Layanan save(Layanan e) {
        List<Object> p = new ArrayList<>(Arrays.asList(e.getNama(), e.getJenis(), e.getTarif()));
        long id;
        if (e.getId() == null) {
            var key = new GeneratedKeyHolder();
            db.sql("INSERT INTO layanan (nama,jenis,tarif) VALUES (?,?,?)").params(p).update(key, "id");
            id = key.getKey().longValue();
        } else {
            id = e.getId();
            p.add(id);
            if (db.sql("UPDATE layanan SET nama = ?, jenis = ?, tarif = ? WHERE id = ?").params(p).update() == 0) throw new EntityNotFoundException("Data tidak ditemukan");
        }
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<Layanan> findById(Long id) {
        return db.sql("SELECT * FROM layanan WHERE id = ?").param(id).query(this::map).optional();
    }

    @Override
    public List<Layanan> findAll() {
        return db.sql("SELECT * FROM layanan ORDER BY id DESC").query(this::map).list();
    }

    @Override
    public void deleteById(Long id) {
        db.sql("DELETE FROM layanan WHERE id = ?").param(id).update();
    }

    private Layanan map(ResultSet r, int row) throws SQLException {
        return Layanan.of(r.getString("jenis"), r.getLong("id"), r.getString("nama"), r.getDouble("tarif"));
    }
}
