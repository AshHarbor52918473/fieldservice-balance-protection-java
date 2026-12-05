package com.example.fieldservice;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class InfraiClient {
    private final HttpClient http;
    private final String apiKey;
    private final String baseUrl;

    public InfraiClient(String apiKey, String baseUrl) {
        this.http = HttpClient.newHttpClient();
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    public String configureAutorecharge(double triggerBalance, double rechargeAmount) throws InfraiException {
        String body = "{\"trigger_balance\":" + triggerBalance + ",\"recharge_amount\":" + rechargeAmount + "}";
        return request("PUT", "/account/autorecharge/configure", body);
    }

    public String sendEmail(String to, String subject, String message) throws InfraiException {
        String body = "{\"to\":\"" + escape(to) + "\",\"subject\":\"" + escape(subject)
                + "\",\"body\":\"" + escape(message) + "\"}";
        return request("POST", "/email/send", body);
    }

    private String request(String method, String path, String body) throws InfraiException {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (!envelope.contains("\"ok\":true")) {
                throw new InfraiException("Infrai request rejected: " + envelope);
            }
            return envelope;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InfraiException("Infrai transport request failed: " + e.getMessage());
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
