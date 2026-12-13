package org.delcom.ifs25021springbootlaundry.config;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.TestDb;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcBerkasRepository;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcLaporanAiRepository;
import org.delcom.ifs25021springbootlaundry.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootlaundry.domain.repository.IAiClient;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppConfigTest {
    @Test
    void semuaBeanDanSeedData(@TempDir Path folder) throws Exception {
        var db = TestDb.baru();
        var cfg = new AppConfig();
        var users = cfg.userRepository(db);
        var layanan = cfg.layananRepository(db);
        var pesanan = cfg.pesananRepository(db);
        assertNotNull(cfg.authUseCase(users));
        assertNotNull(cfg.layananUseCase(layanan));
        assertNotNull(cfg.pesananUseCase(pesanan, layanan));
        IAiClient ai = p -> "ok";
        assertNotNull(cfg.aiUseCase(ai, new JdbcLaporanAiRepository(db)));
        assertNotNull(cfg.berkasUseCase(new FileStorage(folder.toString()), new JdbcBerkasRepository(db)));

        var runner = cfg.siapkanData(db, users, layanan, "admin", "rahasia123");
        runner.run(null);
        runner.run(null);
        assertEquals(1, users.findAll().size());
        assertTrue(users.findByUsername("admin").orElseThrow().passwordHash().startsWith("$2"));
        assertEquals(3, layanan.findAll().size());
    }
}
