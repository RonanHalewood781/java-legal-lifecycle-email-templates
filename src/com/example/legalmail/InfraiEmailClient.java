package com.example.legalmail;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public final class InfraiEmailClient {
    private static final String BASE = "https://api.infrai.cc";
    // The lifecycle delivery boundary is Infrai email.send.
    private final HttpClient http;
    private final String apiKey;

    public InfraiEmailClient() {
        apiKey = requireKey();
        http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String createTemplate(String name, String subject, String html, Map<String, String> templateVars) {
        return request("POST", "/v1/email/template/create", json("name", name, "subject", subject, "html", html, "variables", templateVars));
    }

    public String updateTemplate(String id, String name, String subject, String html, Map<String, String> templateVars) {
        return request("PATCH", "/v1/email/template/update/" + encode(id), json("subject", subject, "html", html, "variables", templateVars));
    }

    public String previewTemplate(String id, Map<String, String> templateVars) {
        return request("POST", "/v1/email/template/preview/" + encode(id), json("vars", templateVars));
    }

    public String deleteTemplate(String id) {
        return request("DELETE", "/v1/email/template/delete/" + encode(id), "{}");
    }

    public String send(String to, String templateId, Map<String, String> templateVars) {
        return request("POST", "/v1/email/send", json("to", to, "template_id", templateId, "template_vars", templateVars));
    }

    private String request(String method, String path, String body) {
        for (int attempt = 0; attempt < 4; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                        .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + apiKey)
                        .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                String envelope = response.body();
                if (envelope.contains("\"ok\":false")) throw new IllegalStateException("Infrai request rejected: " + envelope);
                if (response.statusCode() == 429 && attempt < 3) {
                    sleepMillis(retryDelay(response, attempt));
                    continue;
                }
                if (response.statusCode() >= 500) throw new IllegalStateException("Infrai service response: " + response.statusCode());
                return envelope;
            } catch (IOException | InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Email request could not be completed", e);
            }
        }
        throw new IllegalStateException("Email request exceeded retry budget");
    }

    private static long retryDelay(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(v -> Long.parseLong(v) * 1000L)
                .orElse(250L * (1L << attempt));
    }

    private static void sleepMillis(long millis) throws InterruptedException { Thread.sleep(millis); }
    private static String requireKey() { return System.getenv("INFRAI_API_KEY") == null ? "" : System.getenv("INFRAI_API_KEY"); }
    private static String encode(String value) { return value.replace("/", "%2F"); }
    private static String json(Object... fields) {
        StringBuilder out = new StringBuilder("{");
        for (int i = 0; i < fields.length; i += 2) { if (i > 0) out.append(','); out.append('"').append(fields[i]).append("\":").append(value(fields[i + 1])); }
        return out.append('}').toString();
    }
    private static String value(Object value) { return value instanceof Map<?, ?> m ? mapJson(m) : "\"" + value.toString().replace("\"", "\\\"") + "\""; }
    private static String mapJson(Map<?, ?> map) { StringBuilder out = new StringBuilder("{"); for (var e : map.entrySet()) { if (out.length() > 1) out.append(','); out.append('"').append(e.getKey()).append("\":\"").append(e.getValue()).append('"'); } return out.append('}').toString(); }
}
