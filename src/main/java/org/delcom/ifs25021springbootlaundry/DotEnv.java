package org.delcom.ifs25021springbootlaundry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DotEnv {
    private DotEnv() { }

    public static void load(Path file) {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                int i = line.indexOf('=');
                if (i < 1 || line.startsWith("#")) continue;
                System.setProperty(line.substring(0, i).trim(), line.substring(i + 1).trim());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca .env", e);
        }
    }
}
