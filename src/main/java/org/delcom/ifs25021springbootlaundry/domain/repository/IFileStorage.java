package org.delcom.ifs25021springbootlaundry.domain.repository;

import java.util.Optional;

public interface IFileStorage {
    /** Menyimpan gambar, mengembalikan nama berkas yang tersimpan. */
    String simpan(String namaAsli, byte[] isi);

    /** Membaca berkas sebagai data URI (siap dipakai sebagai src gambar). */
    Optional<String> dataUri(String nama);
}
