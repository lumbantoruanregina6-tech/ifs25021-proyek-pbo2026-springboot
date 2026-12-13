package org.delcom.ifs25021springbootlaundry.adapter.repository;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IRepository;
import java.sql.*;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcPesananRepository implements IRepository<Pesanan, Long> {
    private final JdbcClient db;
    public JdbcPesananRepository(JdbcClient db) { this.db = db; }

    @Override
    public Pesanan save(Pesanan e) {
        List<Object> p = new ArrayList<>(Arrays.asList(e.layananId(), e.userId(), e.jumlah(), e.total(), e.status().name(), e.catatan(), Timestamp.valueOf(e.createdAt())));
        long id;
        if (e.id() == null) {
            var key = new GeneratedKeyHolder();
            db.sql("INSERT INTO pesanan (layanan_id,user_id,jumlah,total,status,catatan,created_at) VALUES (?,?,?,?,?,?,?)").params(p).update(key, "id");
            id = key.getKey().longValue();
        } else {
            id = e.id();
            p.add(id);
            if (db.sql("UPDATE pesanan SET layanan_id = ?, user_id = ?, jumlah = ?, total = ?, status = ?, catatan = ?, created_at = ? WHERE id = ?").params(p).update() == 0) throw new EntityNotFoundException("Data tidak ditemukan");
        }
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<Pesanan> findById(Long id) {
        return db.sql("SELECT * FROM pesanan WHERE id = ?").param(id).query(this::map).optional();
    }

    @Override
    public List<Pesanan> findAll() {
        return db.sql("SELECT * FROM pesanan ORDER BY created_at DESC, id DESC").query(this::map).list();
    }

    @Override
    public void deleteById(Long id) {
        db.sql("DELETE FROM pesanan WHERE id = ?").param(id).update();
    }

    private Pesanan map(ResultSet r, int row) throws SQLException {
        return new Pesanan(r.getLong("id"), r.getLong("layanan_id"), r.getLong("user_id"), r.getDouble("jumlah"),
            r.getDouble("total"), StatusPesanan.valueOf(r.getString("status")), r.getString("catatan"),
            r.getTimestamp("created_at").toLocalDateTime());
    }
}
