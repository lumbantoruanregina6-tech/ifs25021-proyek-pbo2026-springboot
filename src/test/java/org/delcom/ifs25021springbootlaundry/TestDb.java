package org.delcom.ifs25021springbootlaundry;

import org.delcom.ifs25021springbootlaundry.adapter.repository.SchemaInitializer;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.util.UUID;

public final class TestDb {
    private TestDb() { }

    /** Database H2 (mode PostgreSQL) baru dan kosong untuk setiap test. */
    public static JdbcClient baru() {
        var db = JdbcClient.create(new DriverManagerDataSource(
            "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", ""));
        new SchemaInitializer(db).init();
        return db;
    }
}
