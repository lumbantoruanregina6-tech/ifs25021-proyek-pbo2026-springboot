package org.delcom.ifs25021springbootlaundry.adapter.repository;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IUserRepository;
import java.sql.*;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcUserRepository implements IUserRepository {
    private final JdbcClient db;
    public JdbcUserRepository(JdbcClient db) { this.db = db; }

    @Override
    public User save(User e) {
        List<Object> p = new ArrayList<>(Arrays.asList(e.username(), e.passwordHash(), e.fullName(), e.role().name()));
        long id;
        if (e.id() == null) {
            var key = new GeneratedKeyHolder();
            db.sql("INSERT INTO users (username,password_hash,full_name,role) VALUES (?,?,?,?)").params(p).update(key, "id");
            id = key.getKey().longValue();
        } else {
            id = e.id();
            p.add(id);
            if (db.sql("UPDATE users SET username = ?, password_hash = ?, full_name = ?, role = ? WHERE id = ?").params(p).update() == 0) throw new EntityNotFoundException("Data tidak ditemukan");
        }
        return findById(id).orElseThrow();
    }

    @Override
    public Optional<User> findById(Long id) {
        return db.sql("SELECT * FROM users WHERE id = ?").param(id).query(this::map).optional();
    }

    @Override
    public List<User> findAll() {
        return db.sql("SELECT * FROM users ORDER BY id DESC").query(this::map).list();
    }

    @Override
    public void deleteById(Long id) {
        db.sql("DELETE FROM users WHERE id = ?").param(id).update();
    }

    public Optional<User> findByUsername(String username) {
        return db.sql("SELECT * FROM users WHERE username = ?").param(username).query(this::map).optional();
    }

    private User map(ResultSet r, int row) throws SQLException {
        return new User(r.getLong("id"), r.getString("username"), r.getString("password_hash"),
            r.getString("full_name"), Role.valueOf(r.getString("role")));
    }
}