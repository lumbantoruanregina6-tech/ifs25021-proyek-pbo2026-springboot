package org.delcom.ifs25021springbootlaundry.adapter.storage;

import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IFileStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class FileStorage implements IFileStorage {
    private static final Map<String, String> TIPE = Map.of("png", "image/png", "jpg", "image/jpeg",
        "jpeg", "image/jpeg", "gif", "image/gif", "webp", "image/webp");
    private static final int BATAS = 2 * 1024 * 1024;

    private final Path root;

    public FileStorage(@Value("${UPLOAD_DIR:uploads}") String folder) {
        this.root = Path.of(folder).toAbsolutePath().normalize();
    }

    @Override
    public String simpan(String namaAsli, byte[] isi) {
        String ext = ekstensi(namaAsli);
        if (!TIPE.containsKey(ext)) throw new ValidationException("Hanya gambar png, jpg, gif, atau webp");
        if (isi.length == 0 || isi.length > BATAS) throw new ValidationException("Ukuran gambar maksimal 2 MB");
        String nama = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(nama), isi);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan berkas");
        }
        return nama;
    }

    @Override
    public Optional<String> dataUri(String nama) {
        Path berkas = root.resolve(nama).normalize();
        if (!berkas.startsWith(root)) return Optional.empty();
        try {
            byte[] isi = Files.readAllBytes(berkas);
            String tipe = TIPE.getOrDefault(ekstensi(nama), "application/octet-stream");
            return Optional.of("data:" + tipe + ";base64," + Base64.getEncoder().encodeToString(isi));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private static String ekstensi(String nama) {
        if (nama == null) return "";
        int titik = nama.lastIndexOf('.');
        return titik < 0 ? "" : nama.substring(titik + 1).toLowerCase(Locale.ROOT);
    }
}