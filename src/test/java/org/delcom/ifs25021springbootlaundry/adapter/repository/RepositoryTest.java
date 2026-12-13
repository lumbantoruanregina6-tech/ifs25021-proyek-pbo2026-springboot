package org.delcom.ifs25021springbootlaundry.adapter.repository;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class RepositoryTest {
    @Test
    void schemaBisaDijalankanBerulang() {
        var db = TestDb.baru();
        assertDoesNotThrow(() -> new SchemaInitializer(db).init());
    }

    @Test
    void userCrud() {
        var repo = new JdbcUserRepository(TestDb.baru());
        var u = repo.save(new User(null, "u", "h", "U", Role.USER));
        assertEquals("u", repo.findById(u.id()).orElseThrow().username());
        assertEquals("h", repo.findByUsername("u").orElseThrow().passwordHash());
        assertTrue(repo.findByUsername("tidak-ada").isEmpty());
        var diubah = repo.save(new User(u.id(), "u2", "h2", "U2", Role.ADMIN));
        assertEquals("u2", diubah.username());
        assertEquals("U2", diubah.fullName());
        assertEquals(Role.ADMIN, diubah.role());
        assertEquals(1, repo.findAll().size());
        assertThrows(EntityNotFoundException.class, () -> repo.save(new User(9999L, "x", "h", "X", Role.USER)));
        repo.deleteById(u.id());
        assertTrue(repo.findById(u.id()).isEmpty());
    }

    @Test
    void layananCrud() {
        var repo = new JdbcLayananRepository(TestDb.baru());
        var l = repo.save(new LaundryKiloan(null, "K", 7000));
        assertEquals("KILOAN", repo.findById(l.getId()).orElseThrow().getJenis());
        var diubah = repo.save(new LaundryExpress(l.getId(), "E", 12000));
        assertEquals("EXPRESS", diubah.getJenis());
        assertEquals(1, repo.findAll().size());
        assertThrows(EntityNotFoundException.class, () -> repo.save(new LaundrySatuan(9999L, "S", 1)));
        repo.deleteById(l.getId());
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void pesananCrud() {
        var db = TestDb.baru();
        var user = new JdbcUserRepository(db).save(new User(null, "u", "h", "U", Role.USER));
        var layanan = new JdbcLayananRepository(db).save(new LaundryKiloan(null, "K", 7000));
        var repo = new JdbcPesananRepository(db);
        var p = repo.save(new Pesanan(null, layanan.getId(), user.id(), 2, 14000,
            StatusPesanan.DITERIMA, "catatan", LocalDateTime.now()));
        assertEquals(1, repo.findAll().size());
        assertEquals("catatan", repo.findById(p.id()).orElseThrow().catatan());
        var maju = repo.save(new Pesanan(p.id(), p.layananId(), p.userId(), p.jumlah(), p.total(),
            StatusPesanan.DICUCI, p.catatan(), p.createdAt()));
        assertEquals(StatusPesanan.DICUCI, maju.status());
        assertThrows(EntityNotFoundException.class, () -> repo.save(new Pesanan(9999L, layanan.getId(), user.id(),
            1, 1, StatusPesanan.DITERIMA, null, LocalDateTime.now())));
        repo.deleteById(p.id());
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void laporanAi() {
        var repo = new JdbcLaporanAiRepository(TestDb.baru());
        assertTrue(repo.semua().isEmpty());
        repo.simpan("7 hari terakhir", "isi pertama");
        repo.simpan("Tanya jawab", "isi kedua");
        var semua = repo.semua();
        assertEquals(2, semua.size());
        assertEquals("isi kedua", semua.get(0).isi());
        assertEquals("Tanya jawab", semua.get(0).periode());
        assertNotNull(semua.get(0).createdAt());
        assertNotNull(semua.get(0).id());
    }

    @Test
    void berkas() {
        var db = TestDb.baru();
        var user = new JdbcUserRepository(db).save(new User(null, "u", "h", "U", Role.USER));
        var layanan = new JdbcLayananRepository(db).save(new LaundryKiloan(null, "K", 7000));
        var repo = new JdbcBerkasRepository(db);
        assertTrue(repo.fotoUser(user.id()).isEmpty());
        assertTrue(repo.gambarLayanan(layanan.getId()).isEmpty());
        assertTrue(repo.fotoUser(9999L).isEmpty());
        repo.simpanFotoUser(user.id(), "foto.png");
        repo.simpanGambarLayanan(layanan.getId(), "gambar.jpg");
        assertEquals("foto.png", repo.fotoUser(user.id()).orElseThrow());
        assertEquals("gambar.jpg", repo.gambarLayanan(layanan.getId()).orElseThrow());
    }
}
