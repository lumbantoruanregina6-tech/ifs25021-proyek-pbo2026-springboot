package org.delcom.ifs25021springbootlaundry;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {
    @Test
    void membacaBerkasEnv(@TempDir Path folder) throws IOException {
        Path env = folder.resolve(".env");
        Files.writeString(env, "TEST_DOTENV_A= nilai-a \n#TEST_DOTENV_B=komentar\nbaris-tanpa-sama\n=kosong\nTEST_DOTENV_C=x=y\n");
        DotEnv.load(env);
        try {
            assertEquals("nilai-a", System.getProperty("TEST_DOTENV_A"));
            assertNull(System.getProperty("TEST_DOTENV_B"));
            assertEquals("x=y", System.getProperty("TEST_DOTENV_C"));
        } finally {
            System.clearProperty("TEST_DOTENV_A");
            System.clearProperty("TEST_DOTENV_C");
        }
    }

    @Test
    void berkasTidakAdaDiabaikan(@TempDir Path folder) {
        assertDoesNotThrow(() -> DotEnv.load(folder.resolve("tidak-ada")));
    }

    @Test
    void gagalMembaca(@TempDir Path folder) {
        assertThrows(IllegalStateException.class, () -> DotEnv.load(folder));
    }
}
