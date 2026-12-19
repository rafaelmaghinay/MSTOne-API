package com.mstiniofoodplant.mstone.service.ocr;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

/**
 * Optional self-hosted local Vision OCR provider using Ollama (e.g., qwen2.5vl:7b).
 * Activated when app.ocr.provider=ollama.
 */
@Component
public class OllamaReceivingOcrProvider implements ReceivingOcrProvider {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String baseUrl;
    private final String model;

    public OllamaReceivingOcrProvider(
            ObjectMapper objectMapper,
            @Value("${app.ocr.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${app.ocr.ollama.model:qwen2.5vl:7b}") String model) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
        this.baseUrl = (baseUrl != null ? baseUrl.trim().replaceAll("/+$", "") : "http://localhost:11434");
        this.model = (model != null && !model.isBlank()) ? model.trim() : "qwen2.5vl:7b";
    }

    @Override
    public String providerName() {
        return "ollama:" + model;
    }

    @Override
    public String extractStructuredJson(List<ReceivingOcrImage> images, String prompt) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", model);
            root.put("prompt", prompt);
            root.put("stream", false);
            root.put("format", "json");
            ArrayNode encodedImages = root.putArray("images");
            for (ReceivingOcrImage img : images) {
                encodedImages.add(Base64.getEncoder().encodeToString(img.bytes()));
            }

            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/generate"))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Ollama OCR failed with HTTP " + response.statusCode() + ": " + response.body());
            }

            JsonNode body = objectMapper.readTree(response.body());
            String text = GeminiReceivingOcrProvider.stripMarkdownCodeFences(body.path("response").asString(""));
            if (text.isBlank()) {
                throw new IllegalStateException("Ollama OCR returned an empty response.");
            }
            return text;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ollama OCR request was interrupted.");
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to contact local Ollama OCR at " + baseUrl + ": " + ex.getMessage(), ex);
        }
    }
}
