package org.delcom.ifs25021springbootlaundry.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;
import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class OpenAiClientTest {
    private static HttpServer server(int status, String body) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        s.createContext("/chat", ex -> {
            byte[] isi = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, isi.length);
            try (var out = ex.getResponseBody()) {
                out.write(isi);
            }
        });
        s.start();
        return s;
    }

    private static String url(HttpServer s) { return "http://127.0.0.1:" + s.getAddress().getPort() + "/chat"; }

    @Test
    void jawabanBerhasil() throws IOException {
        HttpServer s = server(200, "{\"choices\":[{\"message\":{\"content\":\"halo\"}}]}");
        try {
            assertEquals("halo", new OpenAiClient(url(s), "kunci", "model").tanya("hai"));
        } finally {
            s.stop(0);
        }
    }

    @Test
    void konfigurasiBelumLengkap() {
        assertThrows(DomainException.class, () -> new OpenAiClient("", "k", "m").tanya("x"));
        assertThrows(DomainException.class, () -> new OpenAiClient("http://x", " ", "m").tanya("x"));
        assertThrows(DomainException.class, () -> new OpenAiClient("http://x", "k", "").tanya("x"));
    }

    @Test
    void statusBukan200() throws IOException {
        HttpServer s = server(500, "{}");
        try {
            var klien = new OpenAiClient(url(s), "k", "m");
            var e = assertThrows(DomainException.class, () -> klien.tanya("x"));
            assertTrue(e.getMessage().contains("500"));
        } finally {
            s.stop(0);
        }
    }

    @Test
    void serverTidakBisaDihubungi() throws IOException {
        HttpServer s = server(200, "{}");
        String alamat = url(s);
        s.stop(0);
        assertThrows(DomainException.class, () -> new OpenAiClient(alamat, "k", "m").tanya("x"));
    }

    @Test
    void permintaanTerputus() throws IOException {
        HttpServer s = server(200, "{}");
        try {
            var klien = new OpenAiClient(url(s), "k", "m");
            Thread.currentThread().interrupt();
            try {
                assertThrows(DomainException.class, () -> klien.tanya("x"));
            } finally {
                Thread.interrupted();
            }
        } finally {
            s.stop(0);
        }
    }
}
