package org.delcom.ifs25021springbootlaundry.domain.entity;

import java.time.LocalDateTime;

public record LaporanAi(Long id, String periode, String isi, LocalDateTime createdAt) { }
