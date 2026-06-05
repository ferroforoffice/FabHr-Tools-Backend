package com.fabhr.resumebuilder.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fabhr.resumebuilder.config.AiProperties;
import com.fabhr.resumebuilder.exception.AiServiceException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calls Gemini REST API using Jackson 2 for JSON (Spring Boot 4 HTTP stack uses Jackson 3).
 * Retries on transient overload (503/429) and falls back to alternate models.
 */
@Component
public class GeminiClient {

    private static final int MAX_ATTEMPTS_PER_MODEL = 3;

    private final AiProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public GeminiClient(AiProperties properties, ObjectMapper jackson2ObjectMapper) {
        this.properties = properties;
        this.objectMapper = jackson2ObjectMapper;
        this.restClient = RestClient.builder().build();
    }

    public String generateText(String systemPrompt, String userPrompt) {
        return call(systemPrompt, userPrompt, false);
    }

    public String generateJson(String systemPrompt, String userPrompt) {
        return call(systemPrompt, userPrompt, true);
    }

    private String call(String systemPrompt, String userPrompt, boolean jsonMode) {
        if (!properties.isConfigured()) {
            throw new AiServiceException(
                    "Gemini API key not configured. Set env var GEMINI_API_KEY (exact name, no spaces), "
                            + "or app.ai.api-key in application-local.yml — then restart the backend.");
        }

        AiServiceException lastError = null;
        for (String model : properties.allModels()) {
            for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_MODEL; attempt++) {
                try {
                    return invokeModel(model, systemPrompt, userPrompt, jsonMode);
                } catch (RestClientResponseException ex) {
                    lastError = new AiServiceException(formatGeminiError(model, ex), ex);
                    if (isRetryable(ex) && attempt < MAX_ATTEMPTS_PER_MODEL - 1) {
                        sleepBackoff(attempt);
                        continue;
                    }
                    break;
                } catch (AiServiceException ex) {
                    throw ex;
                } catch (Exception ex) {
                    throw new AiServiceException("Gemini request failed: " + ex.getMessage(), ex);
                }
            }
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new AiServiceException("Gemini is temporarily unavailable. Please try again in a moment.");
    }

    private String invokeModel(String model, String systemPrompt, String userPrompt, boolean jsonMode)
            throws Exception {
        URI uri = UriComponentsBuilder
                .fromUriString(properties.baseUrl().replaceAll("/$", ""))
                .path("/models/{model}:generateContent")
                .queryParam("key", properties.apiKey())
                .buildAndExpand(model)
                .toUri();

        Map<String, Object> body = buildRequest(systemPrompt, userPrompt, jsonMode);
        String requestJson = objectMapper.writeValueAsString(body);
        String responseJson = restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestJson)
                .retrieve()
                .body(String.class);
        if (responseJson == null || responseJson.isBlank()) {
            throw new AiServiceException("Empty response from Gemini");
        }
        JsonNode response = objectMapper.readTree(responseJson);
        return extractText(response);
    }

    private static boolean isRetryable(RestClientResponseException ex) {
        int code = ex.getStatusCode().value();
        return code == 429 || code == 503 || code == 500 || code == 502;
    }

    private static void sleepBackoff(int attempt) {
        try {
            Thread.sleep(500L * (attempt + 1));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private String formatGeminiError(String model, RestClientResponseException ex) {
        String body = ex.getResponseBodyAsString();
        String message = extractErrorMessage(body);
        int code = ex.getStatusCode().value();
        if (code == 503 || code == 429) {
            return "Gemini is temporarily busy (model " + model + "). "
                    + (message != null ? message : "Please wait a moment and try again.");
        }
        if (message != null) {
            return "Gemini API error (" + code + ", model " + model + "): " + message;
        }
        String detail = body;
        if (detail != null && detail.length() > 300) {
            detail = detail.substring(0, 300) + "...";
        }
        return "Gemini API error (" + code + ", model " + model + "): " + detail;
    }

    private String extractErrorMessage(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonNode error = objectMapper.readTree(body).path("error").path("message");
            if (!error.isMissingNode() && !error.asText().isBlank()) {
                return error.asText();
            }
        } catch (Exception ignored) {
            // fall through
        }
        return null;
    }

    private Map<String, Object> buildRequest(String systemPrompt, String userPrompt, boolean jsonMode) {
        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("temperature", 0.35);
        generationConfig.put("maxOutputTokens", 8192);
        if (jsonMode) {
            generationConfig.put("responseMimeType", "application/json");
        }
        return Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))),
                "generationConfig", generationConfig
        );
    }

    private String extractText(JsonNode response) {
        JsonNode candidates = response.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            JsonNode blockReason = response.path("promptFeedback").path("blockReason");
            if (!blockReason.isMissingNode() && !blockReason.asText().isBlank()) {
                throw new AiServiceException("Gemini blocked the request: " + blockReason.asText());
            }
            JsonNode apiError = response.path("error").path("message");
            if (!apiError.isMissingNode()) {
                throw new AiServiceException("Gemini error: " + apiError.asText());
            }
            throw new AiServiceException("No candidates in Gemini response");
        }
        JsonNode parts = candidates.get(0).path("content").path("parts");
        if (!parts.isArray() || parts.isEmpty()) {
            throw new AiServiceException("No text in Gemini response");
        }
        StringBuilder text = new StringBuilder();
        for (JsonNode part : parts) {
            if (part.has("text")) {
                text.append(part.get("text").asText());
            }
        }
        if (text.isEmpty()) {
            throw new AiServiceException("Gemini returned empty text");
        }
        return text.toString().trim();
    }
}
