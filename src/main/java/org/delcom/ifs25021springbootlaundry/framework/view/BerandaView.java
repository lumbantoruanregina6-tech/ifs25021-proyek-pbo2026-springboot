package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import java.util.*;

@com.vaadin.flow.router.PageTitle("Dashboard - LAVANDER")
@Route(value = "", layout = MainLayout.class)
public class BerandaView extends VerticalLayout implements BeforeEnterObserver {
    private final PesananUseCase pesanan;

    public BerandaView(PesananUseCase pesanan) {
        this.pesanan = pesanan;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null) {
            event.forwardTo("login");
            return;
        }
        var data = user.role() == Role.ADMIN ? pesanan.semua(user) : pesanan.milik(user);
        H1 judulHalaman = new H1("Dashboard");
        judulHalaman.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        Div sambutan = new Div(judulHalaman, new Paragraph("Halo, " + user.fullName()),
                        new RouterLink("Buat atau lihat pesanan →", PesananView.class));
        sambutan.addClassName("panduan");
        HorizontalLayout kartu = new HorizontalLayout(
            kartu("🆕 Pesanan baru", data.stream().filter(p -> p.status() == StatusPesanan.DITERIMA).count()),
            kartu("📋 Total pesanan", data.size()),
            kartu("🫧 Sedang diproses", data.stream()
                .filter(p -> p.status() == StatusPesanan.DICUCI || p.status() == StatusPesanan.DISETRIKA).count()),
            kartu("✅ Siap diambil", data.stream().filter(p -> p.status() == StatusPesanan.SELESAI).count()));
        kartu.addClassName("kartu-baris");
        removeAll();
        var grid = new com.vaadin.flow.component.grid.Grid<Pesanan>();
        grid.addColumn(p -> "#" + p.id()).setHeader("No.");
        grid.addColumn(p -> p.createdAt().toLocalDate()).setHeader("Tanggal");
        grid.addColumn(p -> String.format("Rp %,.0f", p.total())).setHeader("Total");
        grid.addComponentColumn(p -> Status.badge(p.status())).setHeader("Status").setAutoWidth(true);
        grid.setItems(data.stream().sorted(Comparator.comparing(Pesanan::createdAt).reversed()).limit(5).toList());
        grid.setAllRowsVisible(true);
        H2 terbaru = new H2("Pesanan terbaru");
        terbaru.getStyle().set("font-size", "var(--lumo-font-size-xl)");
        add(sambutan, kartu, terbaru, grid);
    }

    private Div kartu(String judul, long nilai) {
        Span angka = new Span(String.valueOf(nilai));
        angka.addClassName("angka");
        angka.getStyle()
            .set("display", "block")
            .set("font-size", "var(--lumo-font-size-xl)")
            .set("font-weight", "600");
        Div k = new Div(new Span(judul), angka);
        k.addClassName("kartu");
        return k;
    }
}