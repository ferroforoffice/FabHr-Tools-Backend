package com.fabhr.resumebuilder.dto;

import com.fabhr.resumebuilder.entity.ResumeStatus;

import java.time.Instant;

public record ResumeSummaryDto(
        Long id,
        String title,
        ResumeStatus status,
        String templateName,
        String layoutKey,
        Integer atsScore,
        Instant updatedAt,
        Instant createdAt
) {}
