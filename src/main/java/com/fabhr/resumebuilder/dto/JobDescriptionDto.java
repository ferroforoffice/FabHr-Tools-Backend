package com.fabhr.resumebuilder.dto;

import java.time.Instant;
import java.util.List;

public record JobDescriptionDto(
        Long id,
        Long resumeId,
        String fileName,
        String mimeType,
        List<String> extractedKeywords,
        Instant createdAt
) {}
