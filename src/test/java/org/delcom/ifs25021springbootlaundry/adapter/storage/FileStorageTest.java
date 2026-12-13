package org.delcom.ifs25021springbootlaundry.adapter.storage;

import static org.junit.jupiter.api.Assertions.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {
    private final byte[] isi = {1, 2, 3};

    @Test
    void simpanDanBaca(@TempDir Path folder) {
        var storage = new FileStorage(folder.toString());
        String nama = storage.simpan("Foto.PNG", isi);
        assertTrue(nama.endsWith(".png"));
        assertTrue(Files.exists(folder.resolve(nama)));
        String uri = storage.dataUri(nama).orElseThrow();
        assertEquals("data:image/png;base64," + Base64.getEncoder().encodeToString(isi), uri);
        assertTrue(storage.dataUri(storage.simpan("a.jpg", isi)).orElseThrow().startsWith("data:image/jpeg;"));
    }

    @Test
    void validasiBerkas(@TempDir Path folder) {
        var storage = new FileStorage(folder.toString());
        assertThrows(ValidationException.class, () -> storage.simpan(null, isi));
        assertThrows(ValidationException.class, () -> storage.simpan("tanpa-titik", isi));
        assertThrows(ValidationException.class, () -> storage.simpan("virus.exe", isi));
        assertThrows(ValidationException.class, () -> storage.simpan("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> storage.simpan("a.png", new byte[2 * 1024 * 1024 + 1]));
    }

    @Test
    void gagalMenulis(@TempDir Path folder) throws IOException {
        Path berkas = Files.createFile(folder.resolve("bukan-folder"));
        var storage = new FileStorage(berkas.resolve("sub").toString());
        assertThrows(DomainException.class, () -> storage.simpan("a.png", isi));
    }

    @Test
    void dataUriAmanDanToleran(@TempDir Path folder) throws IOException {
        var storage = new FileStorage(folder.toString());
        assertTrue(storage.dataUri("../di-luar.png").isEmpty());
        assertTrue(storage.dataUri("tidak-ada.png").isEmpty());
        Files.write(folder.resolve("data.bin"), isi);
        assertTrue(storage.dataUri("data.bin").orElseThrow().startsWith("data:application/octet-stream;base64,"));
    }
}
