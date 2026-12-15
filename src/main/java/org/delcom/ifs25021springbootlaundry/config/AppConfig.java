package org.delcom.ifs25021springbootlaundry.config;

import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcLayananRepository;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcPesananRepository;
import org.delcom.ifs25021springbootlaundry.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25021springbootlaundry.adapter.repository.SchemaInitializer;
import org.delcom.ifs25021springbootlaundry.domain.entity.LaundryExpress;
import org.delcom.ifs25021springbootlaundry.domain.entity.LaundryKiloan;
import org.delcom.ifs25021springbootlaundry.domain.entity.LaundrySatuan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.repository.IAiClient;
import org.delcom.ifs25021springbootlaundry.domain.repository.IBerkasRepository;
import org.delcom.ifs25021springbootlaundry.domain.repository.IFileStorage;
import org.delcom.ifs25021springbootlaundry.domain.repository.ILaporanAiRepository;
import org.delcom.ifs25021springbootlaundry.framework.auth.PasswordHasher;
import org.delcom.ifs25021springbootlaundry.usecase.AiUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.AuthUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.BerkasUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.LayananUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.PesananUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class AppConfig {
    @Bean JdbcUserRepository userRepository(JdbcClient db) { return new JdbcUserRepository(db); }
    @Bean JdbcLayananRepository layananRepository(JdbcClient db) { return new JdbcLayananRepository(db); }
    @Bean JdbcPesananRepository pesananRepository(JdbcClient db) { return new JdbcPesananRepository(db); }

    @Bean
    AuthUseCase authUseCase(JdbcUserRepository users) {
        return new AuthUseCase(users, PasswordHasher::hash, PasswordHasher::cocok);
    }

    @Bean
    LayananUseCase layananUseCase(JdbcLayananRepository repo) { return new LayananUseCase(repo); }

    @Bean
    PesananUseCase pesananUseCase(JdbcPesananRepository pesanan, JdbcLayananRepository layanan) {
        return new PesananUseCase(pesanan, layanan);
    }

    @Bean
    AiUseCase aiUseCase(IAiClient ai, ILaporanAiRepository laporan) { return new AiUseCase(ai, laporan); }

    @Bean
    BerkasUseCase berkasUseCase(IFileStorage storage, IBerkasRepository repo) {
        return new BerkasUseCase(storage, repo);
    }

    @Bean
    ApplicationRunner siapkanData(JdbcClient db, JdbcUserRepository users, JdbcLayananRepository layanan,
                                  @Value("${ROOT_USERNAME}") String username,
                                  @Value("${ROOT_PASSWORD}") String password) {
        return args -> {
            new SchemaInitializer(db).init();

            if (users.findByUsername(username).isEmpty()) {
                users.save(new User(null, username, PasswordHasher.hash(password), "Administrator", Role.ADMIN));
            } else {
                // Akun root sudah ada: samakan password dan role-nya dengan .env
                db.sql("UPDATE users SET password = :p, role = :r WHERE username = :u")
                  .param("p", PasswordHasher.hash(password))
                  .param("r", Role.ADMIN.name())
                  .param("u", username)
                  .update();
            }

            if (layanan.findAll().isEmpty()) {
                layanan.save(new LaundryKiloan(null, "Cuci Kiloan Reguler", 7000));
                layanan.save(new LaundrySatuan(null, "Cuci Satuan (Jas/Selimut)", 25000));
                layanan.save(new LaundryExpress(null, "Cuci Express 6 Jam", 12000));
            }
        };
    }
}