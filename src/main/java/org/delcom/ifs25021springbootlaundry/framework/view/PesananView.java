package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.*;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import java.util.*;
import java.util.stream.Collectors;

@PageTitle("Pesanan - LAVANDER")
@Route(value = "pesanan", layout = MainLayout.class)
public class PesananView extends VerticalLayout implements BeforeEnterObserver {
    private final PesananUseCase pesanan;
    private final LayananUseCase layanan;
    private final AuthUseCase auth;
    private final Grid<Pesanan> grid = new Grid<>();
    private Map<Long, String> namaLayanan = Map.of();
    private Map<Long, User> pelanggan = Map.of();

    private final com.vaadin.flow.component.textfield.TextField cari =
        new com.vaadin.flow.component.textfield.TextField("Cari nama atau nomor");
    private final ComboBox<StatusPesanan> status = new ComboBox<>("Status", StatusPesanan.values());
    private final com.vaadin.flow.component.datepicker.DatePicker tanggal =
        new com.vaadin.flow.component.datepicker.DatePicker("Tanggal");

    public PesananView(PesananUseCase pesanan, LayananUseCase layanan, AuthUseCase auth) {
        this.pesanan = pesanan;
        this.layanan = layanan;
        this.auth = auth;
        getElement().setAttribute("role", "main");
        status.setItemLabelGenerator(Status::label);
        status.setClearButtonVisible(true);
        tanggal.setClearButtonVisible(true);
        cari.addValueChangeListener(e -> muat());
        status.addValueChangeListener(e -> muat());
        tanggal.addValueChangeListener(e -> muat());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null) {
            event.forwardTo("login");
            return;
        }
        boolean admin = user.role() == Role.ADMIN;
        grid.removeAllColumns();
        grid.addColumn(p -> "#" + p.id()).setHeader("No.");
        grid.addColumn(p -> p.createdAt().toLocalDate()).setHeader("Tanggal").setAutoWidth(true);
        if (admin) grid.addColumn(this::namaPelanggan).setHeader("Pelanggan");
        grid.addColumn(p -> namaLayanan.get(p.layananId())).setHeader("Layanan").setAutoWidth(true);
        grid.addColumn(Pesanan::jumlah).setHeader("Jumlah");
        grid.addColumn(p -> rupiah(p.total())).setHeader("Total");
        grid.addComponentColumn(p -> Status.badge(p.status())).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(p -> aksi(p, admin)).setHeader("Aksi").setAutoWidth(true);
        Button buat = new Button("+ Tambah Pesanan", e -> form(admin));
        buat.addClassName("utama");
        removeAll();
        HorizontalLayout saring = new HorizontalLayout(cari, status, tanggal);
        saring.addClassName("kartu-baris");
        H1 judul = new H1("Pesanan");
        judul.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        add(judul, buat, saring, grid);
        muat();
    }

    private void muat() {
        User user = AuthSession.user();
        namaLayanan = layanan.cari("", null).stream().collect(Collectors.toMap(Layanan::getId, Layanan::getNama));
        boolean admin = user.role() == Role.ADMIN;
        if (admin) pelanggan = auth.daftarUser(user).stream().collect(Collectors.toMap(User::id, u -> u));
        var data = new ArrayList<>(admin ? pesanan.semua(user) : pesanan.milik(user));
        data.sort(Comparator.comparing(Pesanan::createdAt).reversed());
        String kata = cari.getValue().toLowerCase();
        grid.setItems(data.stream()
            .filter(p -> ("#" + p.id() + " " + namaPelanggan(p)).toLowerCase().contains(kata))
            .filter(p -> status.getValue() == null || p.status() == status.getValue())
            .filter(p -> tanggal.getValue() == null || p.createdAt().toLocalDate().equals(tanggal.getValue()))
            .toList());
    }

    private String namaPelanggan(Pesanan p) {
        User u = pelanggan.get(p.userId());
        return u == null ? AuthSession.user().fullName() : u.fullName();
    }

    private static String rupiah(double nilai) { return String.format("Rp %,.0f", nilai); }

    private HorizontalLayout aksi(Pesanan p, boolean admin) {
        HorizontalLayout baris = new HorizontalLayout(new Button("Struk", e -> struk(p)));
        if (!admin) return baris;
        User pemilik = pelanggan.get(p.userId());
        if (p.status() != StatusPesanan.DIAMBIL)
            baris.add(new Button("Ubah ke " + Status.label(p.status().berikutnya()), e -> jalankan(() -> pesanan.maju(pemilik, p.id()))));
        baris.add(new Button("Hapus", e -> {
            ConfirmDialog d = new ConfirmDialog();
            d.setHeader("Hapus pesanan ini?");
            d.setCancelable(true);
            d.setConfirmText("Hapus");
            d.addConfirmListener(x -> jalankan(() -> pesanan.hapus(pemilik, p.id())));
            d.open();
        }));
        return baris;
    }

    private void struk(Pesanan p) {
        Dialog d = new Dialog();
        d.setHeaderTitle("Struk Laundry #" + p.id());
        d.add(new VerticalLayout(new Span("Tanggal: " + p.createdAt().toLocalDate()),
            new Span("Pelanggan: " + namaPelanggan(p)), new Span("Layanan: " + namaLayanan.get(p.layananId())),
            new Span("Jumlah: " + p.jumlah()), new Span("Total: " + rupiah(p.total())),
            new Span("Status: " + Status.label(p.status()))));
        d.getFooter().add(new Button("Tutup", e -> d.close()));
        d.open();
    }

    private void form(boolean admin) {
        ComboBox<User> siapa = new ComboBox<>("Pelanggan");
        siapa.setItems(pelanggan.values().stream().filter(u -> u.role() == Role.USER).toList());
        siapa.setItemLabelGenerator(User::fullName);
        siapa.setVisible(admin);
        ComboBox<Layanan> pilih = new ComboBox<>("Layanan");
        pilih.setItems(layanan.cari("", null));
        pilih.setItemLabelGenerator(Layanan::getNama);
        NumberField jumlah = new NumberField("Berat / jumlah");
        TextField catatan = new TextField("Catatan");
        Dialog d = new Dialog();
        d.setHeaderTitle("Buat pesanan");
        d.add(new VerticalLayout(siapa, pilih, jumlah, catatan));
        d.getFooter().add(new Button("Batal", e -> d.close()), new Button("Simpan", e -> {
            User pemilik = admin ? siapa.getValue() : AuthSession.user();
            if (pemilik == null) {
                Notification.show("Pilih pelanggan dulu");
                return;
            }
            jalankan(() -> {
                pesanan.buat(pemilik, pilih.getValue() == null ? null : pilih.getValue().getId(),
                    jumlah.getValue(), catatan.getValue());
                d.close();
                Notification.show("Pesanan berhasil disimpan");
            });
        }));
        d.open();
    }

    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
            muat();
        } catch (DomainException ex) {
            Notification.show(ex.getMessage());
        }
    }
}