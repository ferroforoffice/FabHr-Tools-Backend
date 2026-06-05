package com.fabhr.resumebuilder.service;

import java.util.*;

/** Ensures imported resume JSON matches the Angular editor schema. */
public final class ResumeContentNormalizer {

    private ResumeContentNormalizer() {}

    @SuppressWarnings("unchecked")
    public static Map<String, Object> normalize(Map<String, Object> raw) {
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("personalInfo", normalizePersonalInfo((Map<String, Object>) raw.get("personalInfo")));
        content.put("summary", stringOrEmpty(raw.get("summary")));
        content.put("experience", normalizeEntries((List<?>) raw.get("experience"), ResumeContentNormalizer::experienceDefaults));
        content.put("education", normalizeEntries((List<?>) raw.get("education"), ResumeContentNormalizer::educationDefaults));
        content.put("skills", normalizeSkills((List<?>) raw.get("skills")));
        content.put("projects", normalizeEntries((List<?>) raw.get("projects"), ResumeContentNormalizer::projectDefaults));
        content.put("certifications", normalizeEntries((List<?>) raw.get("certifications"), ResumeContentNormalizer::certDefaults));
        content.put("languages", normalizeEntries((List<?>) raw.get("languages"), ResumeContentNormalizer::languageDefaults));
        content.put("achievements", normalizeEntries((List<?>) raw.get("achievements"), ResumeContentNormalizer::achievementDefaults));
        content.put("customSections", normalizeEntries((List<?>) raw.get("customSections"), ResumeContentNormalizer::customDefaults));
        return content;
    }

    private static Map<String, Object> normalizePersonalInfo(Map<String, Object> info) {
        Map<String, Object> pi = new LinkedHashMap<>();
        if (info == null) {
            info = Map.of();
        }
        pi.put("fullName", stringOrEmpty(info.get("fullName")));
        pi.put("jobTitle", stringOrEmpty(info.get("jobTitle")));
        pi.put("email", stringOrEmpty(info.get("email")));
        pi.put("phone", stringOrEmpty(info.get("phone")));
        pi.put("location", stringOrEmpty(info.get("location")));
        pi.put("linkedin", stringOrEmpty(info.get("linkedin")));
        pi.put("website", stringOrEmpty(info.get("website")));
        return pi;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> normalizeEntries(
            List<?> items,
            java.util.function.Supplier<Map<String, Object>> defaults) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object item : items) {
            if (!(item instanceof Map<?, ?> map)) {
                continue;
            }
            Map<String, Object> entry = new LinkedHashMap<>(defaults.get());
            Map<String, Object> src = (Map<String, Object>) map;
            for (String key : entry.keySet()) {
                if ("current".equals(key)) {
                    entry.put(key, boolOrFalse(src.get(key)));
                } else if (src.containsKey(key)) {
                    entry.put(key, stringOrEmpty(src.get(key)));
                }
            }
            if (entry.get("id") == null || stringOrEmpty(entry.get("id")).isBlank()) {
                entry.put("id", UUID.randomUUID().toString());
            }
            out.add(entry);
        }
        return out;
    }

    private static List<String> normalizeSkills(List<?> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .map(ResumeContentNormalizer::stringOrEmpty)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();
    }

    private static Map<String, Object> experienceDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("company", "");
        m.put("role", "");
        m.put("location", "");
        m.put("startDate", "");
        m.put("endDate", "");
        m.put("current", false);
        m.put("description", "");
        return m;
    }

    private static Map<String, Object> educationDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("institution", "");
        m.put("degree", "");
        m.put("location", "");
        m.put("startDate", "");
        m.put("endDate", "");
        m.put("gpa", "");
        return m;
    }

    private static Map<String, Object> projectDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("name", "");
        m.put("url", "");
        m.put("description", "");
        m.put("technologies", "");
        return m;
    }

    private static Map<String, Object> certDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("name", "");
        m.put("issuer", "");
        m.put("date", "");
        return m;
    }

    private static Map<String, Object> languageDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("name", "");
        m.put("level", "");
        return m;
    }

    private static Map<String, Object> achievementDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("title", "");
        m.put("date", "");
        m.put("description", "");
        return m;
    }

    private static Map<String, Object> customDefaults() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", UUID.randomUUID().toString());
        m.put("title", "");
        m.put("content", "");
        return m;
    }

    private static String stringOrEmpty(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value).trim();
    }

    private static boolean boolOrFalse(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        if (value == null) {
            return false;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }
}
