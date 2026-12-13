package org.delcom.ifs25021springbootlaundry.usecase;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {
    private AuthUseCase auth;

    @BeforeEach
    void siap() {
        auth = new AuthUseCase(new JdbcUserRepository(TestDb.baru()), p -> "#" + p, (p, h) -> h.equals("#" + p));
    }

    @Test
    void daftarDanLogin() {
        auth.register("budi", "Budi", "rahasia123");
        assertEquals("budi", auth.login("budi", "rahasia123").username());
        assertThrows(ValidationException.class, () -> auth.register("budi", "B", "rahasia123"));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("tidak-ada", "rahasia123"));
    }

    @Test
    void validasiRegister() {
        assertThrows(ValidationException.class, () -> auth.register(" ", "Ani", "rahasia123"));
        assertThrows(ValidationException.class, () -> auth.register("ani", null, "rahasia123"));
        assertThrows(ValidationException.class, () -> auth.register("ani", "Ani", null));
        assertThrows(ValidationException.class, () -> auth.register("ani", "Ani", "pendek"));
        assertThrows(ValidationException.class, () -> auth.register("ani", "Ani", "a".repeat(73)));
    }

    @Test
    void validasiLogin() {
        assertThrows(ValidationException.class, () -> auth.login("", "x"));
        assertThrows(ValidationException.class, () -> auth.login("budi", " "));
        auth.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> auth.login("budi", "a".repeat(73)));
    }

    @Test
    void ubahProfil() {
        User u = auth.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, " ", null, null));
        assertEquals("Budi Baru", auth.ubahProfil(u, " Budi Baru ", null, "").fullName());
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, "B", null, "passbaru123"));
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, "B", "a".repeat(73), "passbaru123"));
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, "B", "salah", "passbaru123"));
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, "B", "rahasia123", "pendek"));
        assertThrows(ValidationException.class, () -> auth.ubahProfil(u, "B", "rahasia123", "b".repeat(73)));
        User baru = auth.ubahProfil(u, "B", "rahasia123", "passbaru123");
        assertEquals("#passbaru123", baru.passwordHash());
        assertEquals("budi", auth.login("budi", "passbaru123").username());
    }

    @Test
    void daftarUserKhususAdmin() {
        User biasa = auth.register("budi", "Budi", "rahasia123");
        assertThrows(ValidationException.class, () -> auth.daftarUser(null));
        assertThrows(ValidationException.class, () -> auth.daftarUser(biasa));
        User admin = new User(1L, "admin", "h", "Admin", Role.ADMIN);
        assertEquals(1, auth.daftarUser(admin).size());
    }
}
