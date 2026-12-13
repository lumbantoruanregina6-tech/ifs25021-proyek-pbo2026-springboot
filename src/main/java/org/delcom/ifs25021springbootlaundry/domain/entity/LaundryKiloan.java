package org.delcom.ifs25021springbootlaundry.domain.entity;

public class LaundryKiloan extends Layanan {
    public LaundryKiloan(Long id, String nama, double tarif) { super(id, nama, tarif); }

    @Override
    public String getJenis() { return "KILOAN"; }

    @Override
    protected double hitung(double jumlah) { return getTarif() * jumlah; }
}
