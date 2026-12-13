package org.delcom.ifs25021springbootlaundry.framework.auth;

import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;

public final class AuthSession {
    private AuthSession() { }

    public static User user() { return VaadinSession.getCurrent().getAttribute(User.class); }

    public static void login(User user) {
        VaadinService.reinitializeSession(VaadinService.getCurrentRequest());
        VaadinSession.getCurrent().setAttribute(User.class, user);
    }

    public static void logout() { VaadinSession.getCurrent().setAttribute(User.class, null); }
}
