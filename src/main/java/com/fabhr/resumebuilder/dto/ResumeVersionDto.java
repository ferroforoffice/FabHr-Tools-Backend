package com.fabhr.resumebuilder.dto;

import java.time.Instant;
import java.util.Map;

public record ResumeVersionDto(
        Long id,
        int versionNumber,
        String label,
        Map<String, Object> contentJson,
        Instant createdAt
) {}
