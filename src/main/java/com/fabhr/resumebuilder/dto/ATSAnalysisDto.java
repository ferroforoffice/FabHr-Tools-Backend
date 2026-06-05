package com.fabhr.resumebuilder.dto;

import java.time.Instant;
import java.util.List;

public record ATSAnalysisDto(
        Long id,
        int score,
        List<String> missingSkills,
        List<String> suggestions,
        String matchedKeywordsSummary,
        Instant analyzedAt
) {}
