package com.fabhr.resumebuilder.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        String apiKey,
        String baseUrl,
        String model,
        List<String> fallbackModels
) {
    public AiProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://generativelanguage.googleapis.com/v1beta";
        }
        if (model == null || model.isBlank()) {
            model = "gemini-2.0-flash";
        }
        if (fallbackModels == null || fallbackModels.isEmpty()) {
            fallbackModels = List.of("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.5-flash-lite");
        }
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /** Primary model first, then fallbacks (no duplicates). */
    public List<String> allModels() {
        LinkedHashSet<String> models = new LinkedHashSet<>();
        models.add(model);
        models.addAll(fallbackModels);
        return new ArrayList<>(models);
    }
}
