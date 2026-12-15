package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.Layanan;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.BerkasUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.LayananUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;
import java.io.IOException;

@com.vaadin.flow.router.PageTitle("Layanan Laundry - LAVANDER")
@Route(value = "layanan", layout = MainLayout.class)
@SuppressWarnings({"removal", "deprecation"})
public class HomeView extends VerticalLayout implements BeforeEnterObserver {
    private final LayananUseCase layanan;
    private final BerkasUseCase berkas;
    private final TextField cari = new TextField("Cari nama");
    private final ComboBox<String> filter = new ComboBox<>("Jenis", "KILOAN", "SATUAN", "EXPRESS");
    private final Grid<Layanan> grid = new Grid<>();

    public HomeView(LayananUseCase layanan, BerkasUseCase berkas) {
        this.layanan = layanan;
        this.berkas = berkas;
        filter.setClearButtonVisible(true);
        cari.addValueChangeListener(e -> muat());
        filter.addValueChangeListener(e -> muat());
        grid.addComponentColumn(this::gambar).setHeader("Gambar").setAutoWidth(true);
        grid.addColumn(Layanan::getNama).setHeader("Nama").setSortable(true);
        grid.addColumn(Layanan::getJenis).setHeader("Jenis").setSortable(true);
        grid.addColumn(l -> String.format("Rp %,.0f", l.getTarif())).setHeader("Tarif").setComparator(Layanan::getTarif);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.user();
        if (user == null) {
            event.forwardTo("login");
            return;
        }
        removeAll();
        H1 judul = new H1("Katalog Layanan");
        judul.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        add(judul, new Paragraph("Halo, " + user.fullName()),
            new HorizontalLayout(cari, filter), grid);
        if (user.role() == Role.ADMIN) {
            add(new Button("Tambah layanan", e -> form(null)));
            if (grid.getColumnByKey("aksi") == null) {
                grid.addComponentColumn(l -> new HorizontalLayout(
                    new Button("Edit", e -> form(l)),
                    new Button("Hapus", e -> konfirmasiHapus(l)))).setKey("aksi").setHeader("Aksi");
            }
        }
        muat();
    }

    private void muat() { grid.setItems(layanan.cari(cari.getValue(), filter.getValue())); }

    private Component gambar(Layanan l) {
        return berkas.gambarLayanan(l.getId()).<Component>map(uri -> {
            Image img = new Image(uri, l.getNama());
            img.setHeight("40px");
            img.getStyle().set("cursor", "zoom-in");
            img.addClickListener(e -> zoom(uri, l.getNama()));
            return img;
        }).orElseGet(() -> new Span("-"));
    }

    private void zoom(String uri, String nama) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(nama);
        Image img = new Image(uri, nama);
        img.setMaxWidth("100%");
        img.getStyle().set("transition", "transform 0.2s").set("cursor", "zoom-in").set("transform", "scale(1)");
        boolean[] besar = {false};
        img.addClickListener(e -> {
            besar[0] = !besar[0];
            img.getStyle().set("transform", besar[0] ? "scale(1.8)" : "scale(1)");
        });
        dialog.add(img);
        dialog.getFooter().add(new Button("Tutup", e -> dialog.close()));
        dialog.open();
    }

    private void form(Layanan lama) {
        TextField nama = new TextField("Nama");
        ComboBox<String> jenis = new ComboBox<>("Jenis", "KILOAN", "SATUAN", "EXPRESS");
        NumberField tarif = new NumberField("Tarif");
        if (lama != null) {
            nama.setValue(lama.getNama());
            jenis.setValue(lama.getJenis());
            tarif.setValue(lama.getTarif());
        }
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(2 * 1024 * 1024);
        byte[][] isiBerkas = {null};
        String[] namaBerkas = {null};
        upload.addSucceededListener(e -> {
            try {
                isiBerkas[0] = buffer.getInputStream().readAllBytes();
                namaBerkas[0] = e.getFileName();
            } catch (IOException ex) {
                Notification.show("Gagal membaca berkas");
            }
        });
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(lama == null ? "Tambah layanan" : "Edit layanan");
        dialog.add(new VerticalLayout(nama, jenis, tarif, new Span("Gambar layanan (opsional, maks. 2 MB)"), upload));
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), new Button("Simpan", e -> {
            try {
                User pelaku = AuthSession.user();
                Layanan tersimpan = layanan.simpan(pelaku, lama == null ? null : lama.getId(),
                    nama.getValue(), jenis.getValue(), tarif.getValue());
                if (isiBerkas[0] != null)
                    berkas.ubahGambarLayanan(pelaku, tersimpan.getId(), namaBerkas[0], isiBerkas[0]);
                dialog.close();
                muat();
            } catch (DomainException ex) {
                Notification.show(ex.getMessage());
            }
        }));
        dialog.open();
    }

    private void konfirmasiHapus(Layanan l) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Hapus " + l.getNama() + "?");
        dialog.setCancelable(true);
        dialog.setCancelText("Batal");
        dialog.setConfirmText("Hapus");
        dialog.addConfirmListener(e -> {
            try {
                layanan.hapus(AuthSession.user(), l.getId());
                muat();
            } catch (DataIntegrityViolationException ex) {
                Notification.show("Layanan sudah dipakai pesanan");
            }
        });
        dialog.open();
    }
}