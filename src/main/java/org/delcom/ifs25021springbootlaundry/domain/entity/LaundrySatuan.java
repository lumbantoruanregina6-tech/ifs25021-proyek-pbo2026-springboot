package org.delcom.ifs25021springbootlaundry.domain.entity;

public class LaundrySatuan extends Layanan {
    public LaundrySatuan(Long id, String nama, double tarif) { super(id, nama, tarif); }

    @Override
    public String getJenis() { return "SATUAN"; }

    @Override
    protected double hitung(double jumlah) { return getTarif() * Math.ceil(jumlah); }
}
