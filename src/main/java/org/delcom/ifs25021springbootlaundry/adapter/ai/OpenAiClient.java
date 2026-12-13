package org.delcom.ifs25021springbootlaundry.adapter.ai;

import org.delcom.ifs25021springbootlaundry.domain.exception.DomainException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IAiClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class OpenAiClient implements IAiClient {
    private final String endpoint;
    private final String key;
    private final String model;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();

    public OpenAiClient(@Value("${OPENAI_ENDPOINT:}") String endpoint,
                        @Value("${OPENAI_KEY:}") String key,
                        @Value("${OPENAI_MODEL:}") String model) {
        this.endpoint = endpoint;
        this.key = key;
        this.model = model;
    }

    @Override
    public String tanya(String prompt) {
        if (endpoint.isBlank() || key.isBlank() || model.isBlank())
            throw new DomainException("Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL di .env");
        String body = json.writeValueAsString(Map.of("model", model,
            "messages", List.of(Map.of("role", "user", "content", prompt))));
        var request = HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(60))
            .header("Content-Type", "application/json").header("Authorization", "Bearer " + key)
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        try {
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200)
                throw new DomainException("AI menolak permintaan, kode " + response.statusCode());
            return json.readTree(response.body()).path("choices").path(0).path("message").path("content").asString();
        } catch (IOException e) {
            throw new DomainException("Tidak bisa menghubungi AI");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI terputus");
        }
    }
}
