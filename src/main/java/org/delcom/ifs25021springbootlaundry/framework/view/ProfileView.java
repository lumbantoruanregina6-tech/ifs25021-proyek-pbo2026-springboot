package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.usecase.AuthUseCase;
import org.delcom.ifs25021springbootlaundry.usecase.BerkasUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import java.io.IOException;

@com.vaadin.flow.router.PageTitle("Profil - LAVANDER")
@Route(value = "profile", layout = MainLayout.class)
@SuppressWarnings({"removal", "deprecation"})
public class ProfileView extends VerticalLayout implements BeforeEnterObserver {
    private final BerkasUseCase berkas;
    private final TextField nama = new TextField("Nama lengkap");
    private final Div fotoArea = new Div();

    public ProfileView(AuthUseCase auth, BerkasUseCase berkas) {
        this.berkas = berkas;
        PasswordField lama = new PasswordField("Password lama");
        PasswordField baru = new PasswordField("Password baru (kosongkan jika tetap)");

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(2 * 1024 * 1024);
        upload.addSucceededListener(e -> {
            try {
                berkas.ubahFoto(AuthSession.user(), e.getFileName(), buffer.getInputStream().readAllBytes());
                tampilFoto();
                Notification.show("Foto profil disimpan");
            } catch (IOException ex) {
                Notification.show("Gagal membaca berkas");
            } catch (DomainException ex) {
                Notification.show(ex.getMessage());
            }
        });

        H1 judul = new H1("Profil");
        judul.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        add(judul, fotoArea, upload, nama, lama, baru, new Button("Simpan", e -> {
            try {
                AuthSession.login(auth.ubahProfil(AuthSession.user(), nama.getValue(),
                    lama.getValue(), baru.getValue()));
                lama.clear();
                baru.clear();
                Notification.show("Profil disimpan");
            } catch (DomainException ex) {
                Notification.show(ex.getMessage());
            }
        }));
    }

    private void tampilFoto() {
        fotoArea.removeAll();
        berkas.foto(AuthSession.user()).ifPresent(uri -> {
            Image img = new Image(uri, "Foto profil");
            img.setWidth("96px");
            img.setHeight("96px");
            img.getStyle().set("border-radius", "50%").set("object-fit", "cover");
            fotoArea.add(img);
        });
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.user() == null) event.forwardTo("login");
        else {
            nama.setValue(AuthSession.user().fullName());
            tampilFoto();
        }
    }
}