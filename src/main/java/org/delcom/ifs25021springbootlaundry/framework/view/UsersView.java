package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootlaundry.domain.entity.Pesanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.usecase.AuthUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.PesananUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;

@com.vaadin.flow.router.PageTitle("Pelanggan - LAVANDER")
@Route(value = "users", layout = MainLayout.class)
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase auth;
    private final Grid<User> users = new Grid<>();

    public UsersView(AuthUseCase auth, PesananUseCase pesanan) {
        this.auth = auth;
        users.addColumn(User::username).setHeader("Username").setSortable(true);
        users.addColumn(User::fullName).setHeader("Nama");
        users.addColumn(User::role).setHeader("Peran");
        Grid<Pesanan> riwayat = new Grid<>();
        riwayat.addColumn(Pesanan::createdAt).setHeader("Waktu");
        riwayat.addColumn(Pesanan::jumlah).setHeader("Jumlah");
        riwayat.addColumn(Pesanan::total).setHeader("Total (Rp)");
        riwayat.addColumn(Pesanan::status).setHeader("Status");
        users.asSingleSelect().addValueChangeListener(e -> {
            User admin = AuthSession.user();
            if (e.getValue() != null && admin != null && admin.role() == Role.ADMIN)
                riwayat.setItems(pesanan.milik(e.getValue()));
        });
        H1 judul = new H1("Pelanggan");
        judul.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        H2 subjudul = new H2("Pesanan pengguna terpilih (hanya lihat)");
        subjudul.getStyle().set("font-size", "var(--lumo-font-size-xl)");
        add(judul, new com.vaadin.flow.component.button.Button("Tambah pelanggan", e -> tambah()), users, subjudul, riwayat);
    }

    private void tambah() {
        var username = new com.vaadin.flow.component.textfield.TextField("Username");
        var nama = new com.vaadin.flow.component.textfield.TextField("Nama lengkap");
        var sandi = new com.vaadin.flow.component.textfield.PasswordField("Password awal (min. 8)");
        var d = new com.vaadin.flow.component.dialog.Dialog();
        d.setHeaderTitle("Tambah pelanggan");
        d.add(new VerticalLayout(username, nama, sandi));
        d.getFooter().add(new com.vaadin.flow.component.button.Button("Simpan", e -> {
            try {
                auth.register(username.getValue(), nama.getValue(), sandi.getValue());
                users.setItems(auth.daftarUser(AuthSession.user()));
                d.close();
            } catch (org.delcom.ifs25021springbootlaundry.domain.exception.DomainException ex) {
                com.vaadin.flow.component.notification.Notification.show(ex.getMessage());
            }
        }));
        d.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null) event.forwardTo("login");
        else if (user.role() != Role.ADMIN) event.forwardTo("");
        else users.setItems(auth.daftarUser(user));
    }
}