package org.delcom.ifs25021springbootlaundry.usecase;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.*;
import org.delcom.ifs25021springbootlaundry.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BerkasUseCaseTest {
    private final byte[] gambar = {1, 2, 3};
    private final User admin = new User(99L, "admin", "h", "Admin", Role.ADMIN);
    private BerkasUseCase uc;
    private User user;
    private long layananId;

    @BeforeEach
    void siap(@TempDir Path folder) {
        var db = TestDb.baru();
        user = new JdbcUserRepository(db).save(new User(null, "u", "h", "U", Role.USER));
        layananId = new JdbcLayananRepository(db).save(new LaundryKiloan(null, "K", 7000)).getId();
        uc = new BerkasUseCase(new FileStorage(folder.toString()), new JdbcBerkasRepository(db));
    }

    @Test
    void fotoProfil() {
        assertTrue(uc.foto(user).isEmpty());
        uc.ubahFoto(user, "saya.PNG", gambar);
        assertTrue(uc.foto(user).orElseThrow().startsWith("data:image/png;base64,"));
        assertThrows(ValidationException.class, () -> uc.ubahFoto(user, "virus.exe", gambar));
    }

    @Test
    void gambarLayanan() {
        assertTrue(uc.gambarLayanan(layananId).isEmpty());
        uc.ubahGambarLayanan(admin, layananId, "k.jpg", gambar);
        assertTrue(uc.gambarLayanan(layananId).orElseThrow().startsWith("data:image/jpeg;base64,"));
        assertThrows(ValidationException.class, () -> uc.ubahGambarLayanan(null, layananId, "k.jpg", gambar));
        assertThrows(ValidationException.class, () -> uc.ubahGambarLayanan(user, layananId, "k.jpg", gambar));
    }
}
