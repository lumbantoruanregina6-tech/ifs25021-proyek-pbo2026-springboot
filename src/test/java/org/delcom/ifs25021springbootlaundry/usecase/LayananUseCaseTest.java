package org.delcom.ifs25021springbootlaundry.usecase;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcLayananRepository;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LayananUseCaseTest {
    private final User admin = new User(1L, "admin", "h", "Admin", Role.ADMIN);
    private final User biasa = new User(2L, "u", "h", "U", Role.USER);
    private LayananUseCase uc;

    @BeforeEach
    void siap() { uc = new LayananUseCase(new JdbcLayananRepository(TestDb.baru())); }

    @Test
    void simpanCariHapus() {
        var kiloan = uc.simpan(admin, null, "Cuci Kiloan", "KILOAN", 7000.0);
        uc.simpan(admin, null, "Cuci Express", "EXPRESS", 12000.0);
        assertEquals(2, uc.cari(null, null).size());
        assertEquals(1, uc.cari("kiloan", null).size());
        assertEquals(1, uc.cari("cuci", "EXPRESS").size());
        assertEquals(0, uc.cari("cuci", "SATUAN").size());
        var diubah = uc.simpan(admin, kiloan.getId(), "Kiloan Baru", "KILOAN", 8000.0);
        assertEquals("Kiloan Baru", diubah.getNama());
        uc.hapus(admin, kiloan.getId());
        assertEquals(1, uc.cari("", null).size());
    }

    @Test
    void hakAksesDanValidasi() {
        assertThrows(ValidationException.class, () -> uc.simpan(null, null, "A", "KILOAN", 1.0));
        assertThrows(ValidationException.class, () -> uc.simpan(biasa, null, "A", "KILOAN", 1.0));
        assertThrows(ValidationException.class, () -> uc.hapus(biasa, 1L));
        assertThrows(ValidationException.class, () -> uc.simpan(admin, null, "A", null, 1.0));
        assertThrows(ValidationException.class, () -> uc.simpan(admin, null, "A", "KILOAN", null));
    }
}
