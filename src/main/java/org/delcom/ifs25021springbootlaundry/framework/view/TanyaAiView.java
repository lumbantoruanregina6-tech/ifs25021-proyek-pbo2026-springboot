package org.delcom.ifs25021springbootlaundry.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.AiUseCase;
import java.util.concurrent.CompletableFuture;

@com.vaadin.flow.router.PageTitle("Tanya AI - LAVANDER")
@Route(value = "tanya", layout = MainLayout.class)
public class TanyaAiView extends VerticalLayout implements BeforeEnterObserver {
    public TanyaAiView(AiUseCase ai) {
        var tanya = new TextField("Pertanyaanmu");
        tanya.setPlaceholder("Contoh: layanan apa saja yang tersedia atau cara menghilangkan noda kopi?");
        tanya.setWidthFull();
        tanya.setMaxLength(300);
        var loading = new ProgressBar();
        loading.setIndeterminate(true);
        loading.setVisible(false);
        var jawaban = new TextArea("Jawaban");
        jawaban.setWidthFull();
        jawaban.setMinHeight("200px");
        jawaban.setReadOnly(true);
        var simpan = new Button("Simpan Jawaban", e -> {
            ai.simpan("Tanya jawab", tanya.getValue() + "\n\n" + jawaban.getValue());
            Notification.show("Jawaban berhasil disimpan");
        });
        simpan.setEnabled(false);
        var tombol = new Button("Tanya AI");
        tombol.addClassName("utama");
        tombol.addClickListener(e -> {
            String isi = tanya.getValue();
            UI ui = UI.getCurrent();
            loading.setVisible(true);
            tombol.setEnabled(false);
            simpan.setEnabled(false);
            ui.setPollInterval(500);
            CompletableFuture.supplyAsync(() -> ai.jawab(isi))
                .whenComplete((teks, galat) -> ui.access(() -> {
                    loading.setVisible(false);
                    tombol.setEnabled(true);
                    ui.setPollInterval(-1);
                    if (galat != null) Notification.show(galat.getCause().getMessage(), 6000, Notification.Position.MIDDLE);
                    else {
                        jawaban.setValue(teks);
                        simpan.setEnabled(true);
                    }
                }));
        });
        add(new H2("Tanya AI"), new Paragraph(
                "Tanyakan berbagai hal tentang laundry, seperti layanan, proses pencucian, perawatan pakaian, dan noda."),
            tanya, tombol, loading, jawaban, simpan);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.user() == null) event.forwardTo("login");
    }
}