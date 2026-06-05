package com.fabhr.resumebuilder.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fabhr.resumebuilder.config.AiProperties;
import com.fabhr.resumebuilder.dto.AIActionRequest;
import com.fabhr.resumebuilder.dto.AIActionResponse;
import com.fabhr.resumebuilder.exception.AiServiceException;
import com.fabhr.resumebuilder.service.ai.AiJsonUtils;
import com.fabhr.resumebuilder.service.ai.AiPrompts;
import com.fabhr.resumebuilder.service.ai.GeminiClient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIService {

    private static final Map<String, String> ACTION_LABELS = Map.of(
            "improve-summary", "Improved professional summary",
            "rewrite-experience", "Rewritten experience bullet points",
            "make-ats-friendly", "ATS-optimized phrasing",
            "professional-tone", "Professional tone applied",
            "quantify-achievements", "Quantified achievements added",
            "shorten-content", "Condensed content"
    );

    private final AiProperties aiProperties;
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public AIService(AiProperties aiProperties, GeminiClient geminiClient, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.geminiClient = geminiClient;
        this.objectMapper = objectMapper;
    }

    public AIActionResponse execute(AIActionRequest request) {
        String action = request.action().toLowerCase().trim();
        String label = ACTION_LABELS.getOrDefault(action, "AI enhancement");
        String base = request.text() != null && !request.text().isBlank()
                ? request.text().trim()
                : null;
        if (base == null) {
            throw new AiServiceException("No text provided for AI action");
        }
        if (!aiProperties.isConfigured()) {
            return placeholderExecute(action, label, base);
        }
        String system = AiPrompts.systemForAction(action);
        String user = AiPrompts.userForAction(action, base, request.targetSection());
        String result = geminiClient.generateText(system, user);
        return new AIActionResponse(action, result, label + " — updated with Gemini.");
    }

    public Map<String, Object> optimizeForJobDescription(Map<String, Object> content, String jobText) {
        if (content == null) {
            content = new LinkedHashMap<>();
        }
        if (!aiProperties.isConfigured()) {
            throw new AiServiceException(
                    "Gemini API key not configured. Set GEMINI_API_KEY or application-local.yml, then restart.");
        }
        if (jobText == null || jobText.isBlank()) {
            throw new AiServiceException("Job description text is empty");
        }
        try {
            String resumeJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(content);
            String raw = geminiClient.generateJson(
                    AiPrompts.jdOptimizeSystem(),
                    AiPrompts.jdOptimizeUser(resumeJson, jobText));
            Map<String, Object> updated = AiJsonUtils.parseResumeJson(objectMapper, raw);
            mergePreservingStructure(content, updated);
            return content;
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiServiceException("Failed to optimize resume for job description", ex);
        }
    }

    public Map<String, Object> parseResumeFromPlainText(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            throw new AiServiceException("Resume text is empty");
        }
        if (!aiProperties.isConfigured()) {
            throw new AiServiceException(
                    "Gemini API key not configured. Set GEMINI_API_KEY or application-local.yml, then restart.");
        }
        try {
            String raw = geminiClient.generateJson(
                    AiPrompts.resumeImportSystem(),
                    AiPrompts.resumeImportUser(resumeText));
            return AiJsonUtils.parseResumeJson(objectMapper, raw);
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiServiceException("Failed to parse resume from uploaded text", ex);
        }
    }

    @SuppressWarnings("unchecked")
    private void mergePreservingStructure(Map<String, Object> original, Map<String, Object> updated) {
        for (String key : List.of(
                "personalInfo", "summary", "experience", "education", "skills",
                "projects", "certifications", "languages", "achievements", "customSections")) {
            if (updated.containsKey(key)) {
                original.put(key, updated.get(key));
            }
        }
    }

    private AIActionResponse placeholderExecute(String action, String label, String base) {
        String result = switch (action) {
            case "improve-summary" -> base + " Demonstrated track record of delivering high-impact solutions.";
            case "rewrite-experience" -> "• " + base.replace("\n", "\n• ");
            case "make-ats-friendly" -> base.replaceAll("[^a-zA-Z0-9\\s.,;:\\-]", "").trim();
            case "professional-tone" -> base.replace("awesome", "exceptional");
            case "quantify-achievements" -> base + " Increased team velocity by 25%.";
            case "shorten-content" -> base.length() <= 120 ? base : base.substring(0, 117).trim() + "...";
            default -> base;
        };
        return new AIActionResponse(
                action,
                result,
                label + " — placeholder (set GEMINI_API_KEY for real AI).");
    }
}
