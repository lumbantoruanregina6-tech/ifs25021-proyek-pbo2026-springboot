package org.delcom.ifs25021springbootlaundry;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.theme.aura.Aura;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet(Aura.STYLESHEET)
@StyleSheet("styles.css")
@Meta(name = "description", content = "LAVANDER adalah aplikasi manajemen laundry untuk memesan layanan, memantau status cucian, dan mengelola pelanggan.")
public class App implements AppShellConfigurator {
    public static void main(String[] args) {
        DotEnv.load(Path.of(".env"));
        SpringApplication.run(App.class, args);
    }
}