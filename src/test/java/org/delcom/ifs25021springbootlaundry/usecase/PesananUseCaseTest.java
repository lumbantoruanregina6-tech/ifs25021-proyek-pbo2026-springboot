package org.delcom.ifs25021springbootlaundry.usecase;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.*;
import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PesananUseCaseTest {
    private PesananUseCase uc;
    private User pemilik;
    private User lain;
    private User admin;
    private long layananId;

    @BeforeEach
    void siap() {
        var db = TestDb.baru();
        var users = new JdbcUserRepository(db);
        var layananRepo = new JdbcLayananRepository(db);
        pemilik = users.save(new User(null, "a", "h", "A", Role.USER));
        lain = users.save(new User(null, "b", "h", "B", Role.USER));
        admin = new User(99L, "admin", "h", "Admin", Role.ADMIN);
        layananId = layananRepo.save(new LaundryKiloan(null, "K", 7000)).getId();
        uc = new PesananUseCase(new JdbcPesananRepository(db), layananRepo);
    }

    @Test
    void buatMajuHapus() {
        Pesanan p = uc.buat(pemilik, layananId, 2.0, "catatan");
        assertEquals(14000, p.total());
        assertEquals(StatusPesanan.DITERIMA, p.status());
        assertEquals(StatusPesanan.DICUCI, uc.maju(pemilik, p.id()).status());
        assertEquals(1, uc.milik(pemilik).size());
        assertEquals(0, uc.milik(lain).size());
        uc.hapus(pemilik, p.id());
        assertEquals(0, uc.milik(pemilik).size());
    }

    @Test
    void validasiBuat() {
        assertThrows(ValidationException.class, () -> uc.buat(pemilik, null, 1.0, null));
        assertThrows(ValidationException.class, () -> uc.buat(pemilik, layananId, null, null));
        assertThrows(EntityNotFoundException.class, () -> uc.buat(pemilik, 9999L, 1.0, null));
        assertThrows(ValidationException.class, () -> uc.buat(pemilik, layananId, 0.0, null));
    }

    @Test
    void hanyaPemilikBolehMengubah() {
        Pesanan p = uc.buat(pemilik, layananId, 1.0, null);
        assertThrows(EntityNotFoundException.class, () -> uc.maju(lain, p.id()));
        assertThrows(EntityNotFoundException.class, () -> uc.hapus(lain, p.id()));
        assertThrows(EntityNotFoundException.class, () -> uc.maju(pemilik, 9999L));
    }

    @Test
    void semuaKhususAdmin() {
        uc.buat(pemilik, layananId, 1.0, null);
        assertThrows(ValidationException.class, () -> uc.semua(null));
        assertThrows(ValidationException.class, () -> uc.semua(pemilik));
        assertEquals(1, uc.semua(admin).size());
    }
}
