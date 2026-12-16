package org.delcom.ifs25021springbootlaundry.domain.entity;

import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;

public abstract class Layanan {
    private final Long id;
    private final String nama;
    private final double tarif;

    protected Layanan(Long id, String nama, double tarif) {
        if (nama == null || nama.isBlank()) throw new ValidationException("Nama wajib diisi");
        if (Double.isNaN(tarif) || tarif <= 0) throw new ValidationException("Tarif harus > 0");
        this.id = id;
        this.nama = nama;
        this.tarif = tarif;
    }

    public static Layanan of(String jenis, Long id, String nama, double tarif) {
        return switch (jenis) {
            case "KILOAN" -> new LaundryKiloan(id, nama, tarif);
            case "SATUAN" -> new LaundrySatuan(id, nama, tarif);
            case "EXPRESS" -> new LaundryExpress(id, nama, tarif);
            default -> throw new ValidationException("Jenis tidak dikenal");
        };
    }

    public final double hitungHarga(double jumlah) {
        if (Double.isNaN(jumlah) || jumlah <= 0) throw new ValidationException("Jumlah harus > 0");
        return hitung(jumlah);
    }

    protected abstract double hitung(double jumlah);
    public abstract String getJenis();
    public Long getId() { return id; }
    public String getNama() { return nama; }
    public double getTarif() { return tarif; }
}