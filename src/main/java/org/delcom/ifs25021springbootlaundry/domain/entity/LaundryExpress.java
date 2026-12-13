package org.delcom.ifs25021springbootlaundry.domain.entity;

public class LaundryExpress extends Layanan {
    public LaundryExpress(Long id, String nama, double tarif) { super(id, nama, tarif); }

    @Override
    public String getJenis() { return "EXPRESS"; }

    @Override
    protected double hitung(double jumlah) { return getTarif() * jumlah + 10000; }
}
