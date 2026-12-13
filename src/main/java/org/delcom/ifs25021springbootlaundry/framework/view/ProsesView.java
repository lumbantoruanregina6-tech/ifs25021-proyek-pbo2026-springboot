package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;

@com.vaadin.flow.router.PageTitle("Proses Laundry - LAVANDER")
@Route(value = "proses", layout = MainLayout.class)
public class ProsesView extends VerticalLayout implements BeforeEnterObserver {
    private final PesananUseCase pesanan;
    private final Grid<Pesanan> grid = new Grid<>();

    public ProsesView(PesananUseCase pesanan, AuthUseCase auth) {
        this.pesanan = pesanan;
        grid.addColumn(p -> "#" + p.id()).setHeader("No.");
        grid.addColumn(p -> p.createdAt().toLocalDate()).setHeader("Tanggal masuk");
        grid.addComponentColumn(p -> Status.badge(p.status())).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(p -> new Button("Ubah ke " + Status.label(p.status().berikutnya()), e -> {
            User pemilik = auth.daftarUser(AuthSession.user()).stream()
                .filter(u -> u.id() == p.userId()).findFirst().orElseThrow();
            pesanan.maju(pemilik, p.id());
            Notification.show("Status berhasil diubah");
            muat();
        })).setHeader("Aksi").setAutoWidth(true);
        add(new H2("Proses Laundry"), new Paragraph("Klik tombol saat cucian naik ke tahap berikutnya."), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null || user.role() != Role.ADMIN) event.forwardTo(user == null ? "login" : "");
        else muat();
    }

    private void muat() {
        grid.setItems(pesanan.semua(AuthSession.user()).stream()
            .filter(p -> p.status() != StatusPesanan.DIAMBIL).toList());
    }
}