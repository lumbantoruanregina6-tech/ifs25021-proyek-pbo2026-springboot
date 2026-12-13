package org.delcom.ifs25021springbootlaundry.adapter.repository;

import org.delcom.ifs25021springbootlaundry.domain.entity.LaporanAi;
import org.delcom.ifs25021springbootlaundry.domain.repository.ILaporanAiRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class JdbcLaporanAiRepository implements ILaporanAiRepository {
    private final JdbcClient db;

    public JdbcLaporanAiRepository(JdbcClient db) { this.db = db; }

    @Override
    public void simpan(String periode, String isi) {
        db.sql("INSERT INTO laporan_ai (periode, isi) VALUES (?, ?)").param(periode).param(isi).update();
    }

    @Override
    public List<LaporanAi> semua() {
        return db.sql("SELECT * FROM laporan_ai ORDER BY created_at DESC, id DESC").query(this::map).list();
    }

    private LaporanAi map(ResultSet r, int row) throws SQLException {
        return new LaporanAi(r.getLong("id"), r.getString("periode"), r.getString("isi"),
            r.getTimestamp("created_at").toLocalDateTime());
    }
}
