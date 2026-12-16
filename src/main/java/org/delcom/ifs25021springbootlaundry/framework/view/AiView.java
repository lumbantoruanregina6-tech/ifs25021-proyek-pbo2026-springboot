package org.delcom.ifs25021springbootlaundry.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootlaundry.domain.entity.LaporanAi;
import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.Saran;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.AiUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.PesananUseCase;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@com.vaadin.flow.router.PageTitle("AI Assistant - LAVANDER")
@Route(value = "ai", layout = MainLayout.class)
public class AiView extends VerticalLayout implements BeforeEnterObserver {
    private static final String PROMPT_AWAL = "Rekomendasi operasional dan peningkatan layanan laundry";

    /** Kumpulan komponen panel admin, supaya method tidak memiliki terlalu banyak parameter. */
    private record PanelAdmin(TextArea prompt, ComboBox<String> periode, ProgressBar loading,
                              Button tombol, Button terapkan, Grid<Saran> preview,
                              AtomicReference<List<Saran>> terakhir) { }

    private final AiUseCase ai;
    private final Grid<LaporanAi> riwayat = new Grid<>();
    private final VerticalLayout panelAdmin;
    private final VerticalLayout panelUser;

    public AiView(AiUseCase ai, PesananUseCase pesanan) {
        this.ai = ai;
        getElement().setAttribute("role", "main");
        panelAdmin = buatPanelAdmin(pesanan);
        panelUser = buatPanelUser(pesanan);
        panelAdmin.setVisible(false);
        panelUser.setVisible(false);
        var judul = new H1("AI Assistant");
        judul.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        add(judul, panelAdmin, panelUser);
    }

    private static H2 subjudul(String teks) {
        var h = new H2(teks);
        h.getStyle().set("font-size", "var(--lumo-font-size-xl)");
        return h;
    }

    private VerticalLayout buatPanelAdmin(PesananUseCase pesanan) {
        AtomicReference<List<Saran>> terakhir = new AtomicReference<>(List.of());
        var prompt = new TextArea("Prompt");
        prompt.setValue(PROMPT_AWAL);
        prompt.setWidthFull();
        prompt.setMaxLength(300);
        prompt.setMinHeight("100px");
        var periode = new ComboBox<String>("Periode data pesanan", "7 hari terakhir", "30 hari terakhir");
        periode.setValue("7 hari terakhir");
        var loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);
        loading.getElement().setAttribute("aria-label", "Sedang menganalisis");

        Grid<Saran> preview = new Grid<>();
        preview.addColumn(Saran::prioritas).setHeader("Prioritas").setAutoWidth(true);
        preview.addColumn(Saran::judul).setHeader("Saran");
        preview.addColumn(Saran::alasan).setHeader("Alasan");
        preview.setAllRowsVisible(true);

        var terapkan = new Button("Terapkan & Simpan", e -> {
            ai.simpanSaran(periode.getValue(), terakhir.get());
            e.getSource().setEnabled(false);
            Notification.show("Saran diterapkan dan disimpan sebagai laporan");
            muatRiwayat();
        });
        terapkan.setEnabled(false);

        riwayat.addColumn(l -> l.createdAt().toLocalDate()).setHeader("Tanggal").setAutoWidth(true);
        riwayat.addColumn(LaporanAi::periode).setHeader("Periode").setAutoWidth(true);
        riwayat.addColumn(LaporanAi::isi).setHeader("Isi");
        riwayat.setAllRowsVisible(true);

        var tombol = new Button("Generate AI");
        tombol.addClassName("utama");
        var komponen = new PanelAdmin(prompt, periode, loading, tombol, terapkan, preview, terakhir);
        tombol.addClickListener(e -> generate(komponen, pesanan));
        var panel = new VerticalLayout(
            new Paragraph("Tulis prompt, pilih periode, lalu AI menganalisis data pesanan dan memberi 3 saran."),
            prompt, periode, tombol, loading, subjudul("Preview saran"), preview, terapkan,
            subjudul("Riwayat laporan tersimpan"), riwayat);
        panel.setPadding(false);
        return panel;
    }

    private void generate(PanelAdmin p, PesananUseCase pesanan) {
        String isiPrompt = p.prompt().getValue();
        String pilihan = p.periode().getValue();
        if (isiPrompt == null || isiPrompt.isBlank()) {
            Notification.show("Tulis prompt dulu");
            return;
        }
        if (pilihan == null) {
            Notification.show("Pilih periode dulu");
            return;
        }
        var data = pesanan.semua(AuthSession.user());
        UI ui = UI.getCurrent();
        p.loading().setVisible(true);
        p.tombol().setEnabled(false);
        p.terapkan().setEnabled(false);
        ui.setPollInterval(500);
        int hari = pilihan.startsWith("30") ? 30 : 7;
        CompletableFuture.supplyAsync(() -> ai.analisis(isiPrompt, pilihan, hari, data))
            .whenComplete((hasil, galat) -> ui.access(() -> {
                p.loading().setVisible(false);
                p.tombol().setEnabled(true);
                ui.setPollInterval(-1);
                tampilkanHasil(p, hasil, galat);
            }));
    }

    private static void tampilkanHasil(PanelAdmin p, List<Saran> hasil, Throwable galat) {
        if (galat != null) {
            tampilkanGalat(galat);
        } else if (hasil.isEmpty()) {
            p.terakhir().set(List.of());
            p.preview().setItems(p.terakhir().get());
            Notification.show("Belum ada pesanan pada periode ini");
        } else {
            p.terakhir().set(hasil);
            p.preview().setItems(p.terakhir().get());
            p.terapkan().setEnabled(true);
        }
    }

    private static void tampilkanGalat(Throwable galat) {
        Throwable sebab = galat.getCause() != null ? galat.getCause() : galat;
        Notification.show(sebab.getMessage(), 6000, Notification.Position.MIDDLE);
    }

    private VerticalLayout buatPanelUser(PesananUseCase pesanan) {
        var tanya = new TextArea("Pertanyaanmu");
        tanya.setPlaceholder("Contoh: bagaimana status pesananku atau cara menghilangkan noda kopi?");
        tanya.setWidthFull();
        tanya.setMaxLength(300);
        tanya.setMinHeight("100px");
        var loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);
        loading.getElement().setAttribute("aria-label", "Menunggu jawaban AI");
        var jawaban = new TextArea("Jawaban");
        jawaban.setWidthFull();
        jawaban.setMinHeight("200px");
        jawaban.setReadOnly(true);

        var tombol = new Button("Tanya AI");
        tombol.addClassName("utama");
        tombol.addClickListener(e -> {
            String isi = tanya.getValue();
            if (isi == null || isi.isBlank()) {
                Notification.show("Tulis pertanyaan dulu");
                return;
            }
            var data = pesanan.milik(AuthSession.user());
            UI ui = UI.getCurrent();
            loading.setVisible(true);
            tombol.setEnabled(false);
            ui.setPollInterval(500);
            CompletableFuture.supplyAsync(() -> ai.tanyaPelanggan(isi, data))
                .whenComplete((teks, galat) -> ui.access(() -> {
                    loading.setVisible(false);
                    tombol.setEnabled(true);
                    ui.setPollInterval(-1);
                    if (galat != null) {
                        tampilkanGalat(galat);
                    } else {
                        jawaban.setValue(teks);
                    }
                }));
        });
        var panel = new VerticalLayout(
            new Paragraph("Tanyakan soal pesananmu, layanan, perawatan pakaian, atau noda. "
                + "AI hanya membaca pesanan milikmu sendiri."),
            tanya, tombol, loading, jawaban);
        panel.setPadding(false);
        return panel;
    }

    private void muatRiwayat() { riwayat.setItems(ai.riwayat()); }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var user = AuthSession.user();
        if (user == null) {
            event.forwardTo("login");
            return;
        }
        boolean admin = user.role() == Role.ADMIN;
        panelAdmin.setVisible(admin);
        panelUser.setVisible(!admin);
        if (admin) muatRiwayat();
    }
}