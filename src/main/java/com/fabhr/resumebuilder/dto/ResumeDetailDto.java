package com.fabhr.resumebuilder.dto;

import com.fabhr.resumebuilder.entity.ResumeStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ResumeDetailDto(
        Long id,
        String title,
        ResumeStatus status,
        Long templateId,
        String templateName,
        String layoutKey,
        Integer atsScore,
        Map<String, Object> contentJson,
        List<String> sectionOrder,
        String publicSlug,
        Instant updatedAt,
        Instant createdAt
) {}
