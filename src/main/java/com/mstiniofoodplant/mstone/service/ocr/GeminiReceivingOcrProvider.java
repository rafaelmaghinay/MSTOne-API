package com.mstiniofoodplant.mstone.service.ocr;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

/**
 * Google Gemini Vision OCR provider (default: gemini-2.5-flash via Google AI Studio free tier).
 * Uses Java's built-in HttpClient with strict JSON output mode.
 */
@Component
public class GeminiReceivingOcrProvider implements ReceivingOcrProvider {

    private static final String GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String model;

    @Autowired
    public GeminiReceivingOcrProvider(
            ObjectMapper objectMapper,
            @Value("${app.ocr.gemini.api-key:}") String apiKey,
            @Value("${app.ocr.gemini.model:gemini-3.5-flash-lite}") String model) {
        this(
                objectMapper,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build(),
                apiKey,
                model
        );
    }

    GeminiReceivingOcrProvider(
            ObjectMapper objectMapper,
            HttpClient httpClient,
            String apiKey,
            String model) {
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = (model != null && !model.isBlank()) ? model.trim() : "gemini-3.5-flash-lite";
    }

    @Override
    public String providerName() {
        return "gemini:" + model;
    }

    @Override
    public String extractStructuredJson(List<ReceivingOcrImage> images, String prompt) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is not configured on the Spring Boot server. " +
                    "Set the GEMINI_API_KEY environment variable and restart the API."
            );
        }

        try {
            ObjectNode payload = buildRequestPayload(images, prompt);
            String requestBody = objectMapper.writeValueAsString(payload);

            String encodedModel = URLEncoder.encode(model, StandardCharsets.UTF_8);
            String encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
            URI uri = URI.create(GEMINI_API_BASE + encodedModel + ":generateContent?key=" + encodedKey);

            HttpRequest httpRequest = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(parseGeminiError(response.statusCode(), response.body()));
            }

            return extractTextFromResponse(response.body());
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini OCR request was interrupted.");
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to contact Gemini OCR API: " + ex.getMessage(), ex);
        }
    }

    ObjectNode buildRequestPayload(List<ReceivingOcrImage> images, String prompt) {
        ObjectNode root = objectMapper.createObjectNode();
        ArrayNode contents = root.putArray("contents");
        ObjectNode userTurn = contents.addObject();
        userTurn.put("role", "user");
        ArrayNode parts = userTurn.putArray("parts");

        parts.addObject().put("text", prompt);

        for (ReceivingOcrImage img : images) {
            parts.addObject().put("text", "Attached image: " + img.formLabel());
            ObjectNode inlineData = parts.addObject().putObject("inline_data");
            inlineData.put("mime_type", img.mimeType());
            inlineData.put("data", Base64.getEncoder().encodeToString(img.bytes()));
        }

        ObjectNode genConfig = root.putObject("generationConfig");
        genConfig.put("temperature", 0.0);
        genConfig.put("responseMimeType", "application/json");
        return root;
    }

    String extractTextFromResponse(String responseBody) {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode candidates = root.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            throw new IllegalStateException("Gemini OCR returned no candidates. Please retake a clearer photo.");
        }
        JsonNode parts = candidates.get(0).path("content").path("parts");
        if (!parts.isArray() || parts.isEmpty()) {
            throw new IllegalStateException("Gemini OCR returned an empty response.");
        }
        StringBuilder sb = new StringBuilder();
        for (JsonNode part : parts) {
            String text = part.path("text").asString("");
            if (!text.isEmpty()) {
                sb.append(text);
            }
        }
        String raw = stripMarkdownCodeFences(sb.toString());
        if (raw.isBlank()) {
            throw new IllegalStateException("Gemini OCR returned blank text.");
        }
        return raw;
    }

    private String parseGeminiError(int statusCode, String body) {
        try {
            JsonNode err = objectMapper.readTree(body).path("error");
            String msg = err.path("message").asString("");
            if (!msg.isBlank()) {
                if (statusCode == 429) {
                    return "Gemini free-tier rate limit reached (" + msg + "). Please wait a few seconds and retry.";
                }
                if (statusCode == 400 || statusCode == 403) {
                    return "Gemini API rejected the request (" + statusCode + "): " + msg;
                }
                return "Gemini OCR error (" + statusCode + "): " + msg;
            }
        } catch (Exception ignored) {
            // Fall through to generic message
        }
        return "Gemini OCR request failed with HTTP " + statusCode;
    }

    static String stripMarkdownCodeFences(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline >= 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}
