package org.delcom.ifs25021springbootlaundry.domain.repository;

import org.delcom.ifs25021springbootlaundry.domain.entity.LaporanAi;
import java.util.List;

public interface ILaporanAiRepository {
    void simpan(String periode, String isi);
    List<LaporanAi> semua();
}
