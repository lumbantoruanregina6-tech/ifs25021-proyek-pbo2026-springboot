package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;

@com.vaadin.flow.router.PageTitle("Laporan - LAVANDER")
@Route(value = "laporan", layout = MainLayout.class)
public class LaporanView extends VerticalLayout implements BeforeEnterObserver {
    private final PesananUseCase pesanan;

    public LaporanView(PesananUseCase pesanan) { this.pesanan = pesanan; }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null || user.role() != Role.ADMIN) {
            event.forwardTo(user == null ? "login" : "");
            return;
        }
        var data = pesanan.semua(user);
        HorizontalLayout baris = new HorizontalLayout(
            kartu("Total pesanan", String.valueOf(data.size())),
            kartu("Belum diambil", String.valueOf(data.stream().filter(p -> p.status() != StatusPesanan.DIAMBIL).count())),
            kartu("Nilai pesanan", String.format("Rp %,.0f", data.stream().mapToDouble(Pesanan::total).sum())));
        baris.addClassName("kartu-baris");
        removeAll();
        add(new H2("Laporan"), baris);
    }

    private Div kartu(String judul, String nilai) {
        Div k = new Div(new Span(judul), new H3(nilai));
        k.addClassName("kartu");
        return k;
    }
}