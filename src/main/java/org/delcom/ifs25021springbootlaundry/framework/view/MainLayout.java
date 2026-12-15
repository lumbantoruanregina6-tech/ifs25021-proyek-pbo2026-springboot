package org.delcom.ifs25021springbootlaundry.framework.view;

import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.framework.auth.AuthSession;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {
    public MainLayout() {
        var user = AuthSession.user();
        boolean admin = user != null && user.role() == Role.ADMIN;

        VerticalLayout menu = new VerticalLayout(
            new H3("🪻 LAVANDER"),
            new RouterLink("🏠 Dashboard", BerandaView.class),
            new RouterLink(admin ? "📋 Pesanan" : "📋 Pesanan Saya", PesananView.class),
            new RouterLink("🧼 Layanan Laundry", HomeView.class),
            new RouterLink("🤖 AI Assistant", AiView.class));

        if (admin) {
            menu.add(new RouterLink("👥 Pelanggan", UsersView.class),
                new RouterLink("📊 Laporan", LaporanView.class));
        }

        Button logout = new Button("🚪 Logout", e -> {
            AuthSession.logout();
            UI.getCurrent().navigate("login");
        });
        menu.add(new RouterLink("👤 Profil", ProfileView.class), logout);
        menu.addClassName("menu");
        menu.getElement().setAttribute("role", "navigation");
        menu.getElement().setAttribute("aria-label", "Menu utama");

        setPrimarySection(Section.DRAWER);
        addToDrawer(menu);
        addToNavbar(new Header(new DrawerToggle()));
        addClassName("laundry");
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute("role", "main");
        }
    }
}