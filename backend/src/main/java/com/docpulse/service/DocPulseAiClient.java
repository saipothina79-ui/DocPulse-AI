package com.docpulse.service;

import com.docpulse.model.GenerateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class DocPulseAiClient {
    private final HttpClient client;
    private final ObjectMapper mapper;
    private final String aiUrl;

    public DocPulseAiClient(@Value("${docpulse.ai.url}") String aiUrl, ObjectMapper mapper) {
        this.aiUrl = aiUrl;
        this.mapper = mapper;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    public Map<String, Object> generate(GenerateRequest req) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("service_name", safe(req.getServiceName(), 100));
        payload.put("version_from", safe(req.getVersionFrom(), 50));
        payload.put("version_to", safe(req.getVersionTo(), 50));
        payload.put("openapi_text", safe(req.getOpenApiText(), 20000));
        payload.put("commit_messages", safe(req.getCommitMessages(), 20000));

        String body = mapper.writeValueAsString(payload);

        HttpRequest httpReq = HttpRequest.newBuilder()
                .uri(URI.create(aiUrl + "/infer/docpulse"))
                .timeout(Duration.ofSeconds(12))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = client.send(httpReq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return mapper.readValue(resp.body(), Map.class);
        }
        throw new RuntimeException("AI service error: status=" + resp.statusCode() + " body=" + resp.body());
    }

    private String safe(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) : s;
    }
}
