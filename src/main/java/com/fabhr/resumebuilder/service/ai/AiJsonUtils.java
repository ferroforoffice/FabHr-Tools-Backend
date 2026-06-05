package com.fabhr.resumebuilder.service.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fabhr.resumebuilder.exception.AiServiceException;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AiJsonUtils {

    private static final Pattern JSON_FENCE = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    private AiJsonUtils() {}

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseResumeJson(ObjectMapper mapper, String raw) {
        String trimmed = stripFences(raw.trim());
        try {
            return mapper.readValue(trimmed, new TypeReference<>() {});
        } catch (Exception first) {
            int start = trimmed.indexOf('{');
            int end = trimmed.lastIndexOf('}');
            if (start >= 0 && end > start) {
                try {
                    return mapper.readValue(trimmed.substring(start, end + 1), new TypeReference<>() {});
                } catch (Exception ignored) {
                    // fall through
                }
            }
            throw new AiServiceException("AI returned invalid resume JSON: " + first.getMessage(), first);
        }
    }

    private static String stripFences(String text) {
        Matcher matcher = JSON_FENCE.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return text;
    }
}
