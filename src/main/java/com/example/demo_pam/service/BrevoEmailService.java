package com.example.demo_pam.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class BrevoEmailService {

    private final RestClient client;
    private final String senderEmail;
    private final String apiKey;

    public BrevoEmailService(@Value("${app.brevo.sender-email}") String senderEmail,
                             @Value("${app.brevo.api-key}") String apiKey) {
        this.senderEmail = senderEmail.trim();
        this.apiKey = apiKey.trim();
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    public boolean isAvailable() {
        return !senderEmail.isBlank() && !apiKey.isBlank();
    }

    public void send(List<String> recipients, String subject, String content, boolean html) {
        if (!isAvailable()) {
            throw new IllegalStateException("Configure BREVO_EMAIL y BREVO_API_KEY");
        }
        try {
            client.post()
                    .uri("https://api.brevo.com/v3/smtp/email")
                    .header("api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "sender", Map.of("email", senderEmail),
                            "to", recipients.stream().map(email -> Map.of("email", email)).toList(),
                            "subject", subject,
                            html ? "htmlContent" : "textContent", content))
                    .exchange((request, response) -> {
                        if (!response.getStatusCode().is2xxSuccessful()) {
                            throw new IllegalStateException("Brevo respondió HTTP " + response.getStatusCode().value());
                        }
                        return null;
                    });
        } catch (RestClientException e) {
            throw new IllegalStateException("No se pudo conectar con la API de Brevo");
        }
    }
}
