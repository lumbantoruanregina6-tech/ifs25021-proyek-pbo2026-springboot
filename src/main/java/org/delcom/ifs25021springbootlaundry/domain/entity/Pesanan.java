package org.delcom.ifs25021springbootlaundry.domain.entity;

import java.time.LocalDateTime;

public record Pesanan(Long id, long layananId, long userId, double jumlah, double total,
                      StatusPesanan status, String catatan, LocalDateTime createdAt) { }
