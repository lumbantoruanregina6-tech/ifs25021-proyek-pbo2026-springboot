package org.delcom.ifs25021springbootlaundry.domain.entity;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;

public enum StatusPesanan {
    DITERIMA, DICUCI, DISETRIKA, SELESAI, DIAMBIL;

    public StatusPesanan berikutnya() {
        if (this == DIAMBIL) throw new ValidationException("Status sudah akhir");
        return values()[ordinal() + 1];
    }
}
