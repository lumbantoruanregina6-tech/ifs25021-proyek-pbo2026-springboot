package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import com.vaadin.flow.component.html.*;

final class Status {
    private Status() { }

    static String label(StatusPesanan s) {
        return switch (s) {
            case DITERIMA -> "Menunggu Konfirmasi";
            case DICUCI -> "Sedang Dicuci";
            case DISETRIKA -> "Sedang Disetrika";
            case SELESAI -> "Siap Diambil";
            case DIAMBIL -> "Selesai";
        };
    }

    static Span badge(StatusPesanan s) {
        Span span = new Span(label(s));
        span.addClassNames("status", s.name());
        return span;
    }
}