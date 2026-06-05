package com.fabhr.resumebuilder.dto;

import java.util.List;
import java.util.Map;

/** Mirrors the Angular resume content model stored as JSON. */
public record ResumeContentDto(
        Map<String, Object> personalInfo,
        String summary,
        List<Map<String, Object>> experience,
        List<Map<String, Object>> education,
        List<String> skills,
        List<Map<String, Object>> projects,
        List<Map<String, Object>> certifications,
        List<Map<String, Object>> languages,
        List<Map<String, Object>> achievements,
        List<Map<String, Object>> customSections
) {}
