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

@PageTitle("Masuk | LAVANDER")
@Route("login")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    public LoginView(AuthUseCase auth) {
        getElement().setAttribute("role", "main");

        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        username.getElement().executeJs("this.inputElement.id = 'login-username'");
        password.getElement().executeJs("this.inputElement.id = 'login-password'");
        Button tombol = new Button("Masuk", e -> {
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("");
            } catch (DomainException ex) {
                Notification.show(ex.getMessage());
            }
        });
        tombol.addClickShortcut(Key.ENTER);
        tombol.setId("login-submit");
        tombol.addClassName("utama");
        add(new H1("🪻 LAVANDER"), new com.vaadin.flow.component.html.Paragraph("Pesan cucian dan pantau statusnya"), username, password, tombol, new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        setAlignItems(Alignment.CENTER);
        addClassName("auth");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.user() != null) event.forwardTo("");
    }
}