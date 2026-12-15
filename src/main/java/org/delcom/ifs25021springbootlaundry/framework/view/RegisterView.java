package org.delcom.ifs25021springbootlaundry.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import org.delcom.ifs25021springbootlaundry.usecase.AuthUseCase;

@PageTitle("Daftar Akun | LAVANDER")
@Route("register")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    public RegisterView(AuthUseCase auth) {
        getElement().setAttribute("role", "main");   // landmark main

        TextField username = new TextField("Username");
        TextField nama = new TextField("Nama lengkap");
        PasswordField password = new PasswordField("Password (min. 8 karakter)");
        Button tombol = new Button("Daftar", e -> {
            try {
                auth.register(username.getValue(), nama.getValue(), password.getValue());
                Notification.show("Pendaftaran berhasil, silakan login");
                UI.getCurrent().navigate("login");
            } catch (DomainException ex) {
                Notification.show(ex.getMessage());
            }
        });
        tombol.addClickShortcut(Key.ENTER);
        tombol.setId("register-submit");
        tombol.addClassName("utama");
        add(new H1("Daftar Akun"), username, nama, password, tombol,
            new RouterLink("Sudah punya akun? Login", LoginView.class));
        setAlignItems(Alignment.CENTER);
        addClassName("auth");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.user() != null) event.forwardTo("");
    }
}